package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.BusquedaPorIngredientesRequest;
import es.safareyes.smartchef.dto.response.RecetaIngredienteResponse;
import es.safareyes.smartchef.dto.response.RecetaSugeridaResponse;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import es.safareyes.smartchef.entity.TipoPreferencia;
import es.safareyes.smartchef.mapper.RecetaMapper;
import es.safareyes.smartchef.repository.DespensaRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.projection.CoincidenciaView;
import es.safareyes.smartchef.service.ReglasNegocio;
import es.safareyes.smartchef.service.SugerenciaService;
import es.safareyes.smartchef.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SugerenciaServiceImpl implements SugerenciaService {

    private final RecetaRepository recetaRepository;
    private final DespensaRepository despensaRepository;
    private final UsuarioService usuarioService;
    private final RecetaMapper recetaMapper;
    private final Clock clock;

    @Override
    public List<RecetaSugeridaResponse> buscarPorIngredientes(Long usuarioId, BusquedaPorIngredientesRequest request) {
        BusquedaPorIngredientesRequest peticion = request != null
                ? request
                : new BusquedaPorIngredientesRequest(null, null, null, null, null);

        // Ingredientes de partida: la lista indicada o, si no hay, la despensa SIN caducados (RN-04)
        Set<Long> disponibles = new HashSet<>();
        if (peticion.ingredienteIds() != null && !peticion.ingredienteIds().isEmpty()) {
            disponibles.addAll(peticion.ingredienteIds());
        } else {
            LocalDate hoy = LocalDate.now(clock);
            disponibles.addAll(despensaRepository.findIdsIngredientesDisponibles(usuarioId, hoy));
            long caducados = despensaRepository.countByUsuarioIdAndFechaCaducidadLessThan(usuarioId, hoy);
            log.debug("Usuario {}: {} ingredientes caducados no cuentan en la búsqueda", usuarioId, caducados);
        }
        if (disponibles.isEmpty()) {
            return List.of();
        }

        // RN-03: sin filtros explícitos se aplican las preferencias guardadas
        Boolean vegetariana = peticion.vegetariana();
        Boolean sinGluten = peticion.sinGluten();
        Boolean rapida = peticion.rapida();
        Boolean economica = peticion.economica();
        if (vegetariana == null && sinGluten == null && rapida == null && economica == null) {
            Set<TipoPreferencia> guardadas = usuarioService.preferenciasDe(usuarioId);
            vegetariana = guardadas.contains(TipoPreferencia.VEGETARIANA);
            sinGluten = guardadas.contains(TipoPreferencia.SIN_GLUTEN);
            rapida = guardadas.contains(TipoPreferencia.RAPIDA);
            economica = guardadas.contains(TipoPreferencia.ECONOMICA);
        }

        // Q3: coincidencias calculadas en la base de datos (ya ordenadas por porcentaje descendente)
        List<CoincidenciaView> coincidencias = recetaRepository.buscarCoincidencias(disponibles);
        if (coincidencias.isEmpty()) {
            return List.of();
        }

        // Q8: las recetas con sus ingredientes, en una sola consulta
        Map<Long, Receta> recetas = recetaRepository
                .findConIngredientesByIdIn(coincidencias.stream().map(CoincidenciaView::getRecetaId).toList())
                .stream().collect(Collectors.toMap(Receta::getId, Function.identity()));

        List<RecetaSugeridaResponse> resultado = new ArrayList<>();
        for (CoincidenciaView c : coincidencias) {
            Receta receta = recetas.get(c.getRecetaId());
            if (receta == null || !cumplePreferencias(receta, vegetariana, sinGluten, rapida, economica)) {
                continue;
            }
            List<RecetaIngrediente> faltantes = receta.getIngredientes().stream()
                    .filter(ri -> !disponibles.contains(ri.getIngrediente().getId()))
                    .toList();
            List<RecetaIngredienteResponse> faltantesDto = recetaMapper.toIngredienteResponses(faltantes);
            BigDecimal porcentaje = BigDecimal.valueOf(c.getDisponibles() * 100.0 / c.getTotalIngredientes())
                    .setScale(1, RoundingMode.HALF_UP);
            resultado.add(new RecetaSugeridaResponse(recetaMapper.toResumen(receta),
                    c.getTotalIngredientes().intValue(), c.getDisponibles().intValue(), porcentaje, faltantesDto));
        }
        log.info("Búsqueda por ingredientes del usuario {}: {} propuestas", usuarioId, resultado.size());
        return resultado;
    }

    private boolean cumplePreferencias(Receta r, Boolean vegetariana, Boolean sinGluten, Boolean rapida, Boolean economica) {
        if (Boolean.TRUE.equals(vegetariana) && !r.isVegetariana()) {
            return false;
        }
        if (Boolean.TRUE.equals(sinGluten) && !r.isSinGluten()) {
            return false;
        }
        if (Boolean.TRUE.equals(rapida) && r.getTiempoPreparacion() > ReglasNegocio.MINUTOS_MAX_RAPIDA) {
            return false;
        }
        return !Boolean.TRUE.equals(economica) || r.getCostePorRacion().compareTo(ReglasNegocio.COSTE_MAX_ECONOMICA) <= 0;
    }
}
