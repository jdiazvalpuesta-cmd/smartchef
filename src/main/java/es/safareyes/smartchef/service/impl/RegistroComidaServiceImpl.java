package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.RegistroComidaCreateRequest;
import es.safareyes.smartchef.dto.response.DiaSemanaResponse;
import es.safareyes.smartchef.dto.response.RegistroComidaResponse;
import es.safareyes.smartchef.dto.response.ResumenDiaDto;
import es.safareyes.smartchef.dto.response.SemanaResponse;
import es.safareyes.smartchef.entity.Despensa;
import es.safareyes.smartchef.entity.MomentoComida;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import es.safareyes.smartchef.entity.RegistroComida;
import es.safareyes.smartchef.entity.TipoNotificacion;
import es.safareyes.smartchef.entity.TipoRecurso;
import es.safareyes.smartchef.exception.ConflictoException;
import es.safareyes.smartchef.exception.PermisoDenegadoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.exception.ReglaNegocioException;
import es.safareyes.smartchef.mapper.RegistroComidaMapper;
import es.safareyes.smartchef.repository.DespensaRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.RegistroComidaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.NotificacionService;
import es.safareyes.smartchef.service.RegistroComidaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegistroComidaServiceImpl implements RegistroComidaService {

    private static final Locale ES = Locale.forLanguageTag("es-ES");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM");

    private final RegistroComidaRepository registroRepository;
    private final RecetaRepository recetaRepository;
    private final DespensaRepository despensaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RegistroComidaMapper registroMapper;
    private final NotificacionService notificacionService;
    private final Clock clock;

    // ------------------------------------------------------------------ RN-07

    @Override
    @Transactional
    public RegistroComidaResponse registrar(Long usuarioId, RegistroComidaCreateRequest request) {
        LocalDate hoy = LocalDate.now(clock);
        if (request.fecha().isAfter(hoy)) {
            throw new ReglaNegocioException("No se pueden registrar comidas en fechas futuras");
        }
        // Un registro por día y momento: un duplicado da 409
        if (registroRepository.existsByUsuarioIdAndFechaAndMomento(usuarioId, request.fecha(), request.momento())) {
            throw new ConflictoException("Ya has registrado una comida para el " + request.fecha()
                    + " en el momento " + request.momento());
        }

        boolean descontar = Boolean.TRUE.equals(request.descontarDespensa());
        int raciones = request.raciones() != null ? request.raciones() : 1;

        Receta receta = null;
        if (request.recetaId() != null) {
            receta = recetaRepository.findDetalleById(request.recetaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + request.recetaId()));
            if (!receta.isActiva()) {
                throw new ReglaNegocioException("No se puede registrar una receta retirada");
            }
        } else if (descontar) {
            throw new ReglaNegocioException("Para descontar de la despensa hay que indicar una receta");
        }

        RegistroComida registro = new RegistroComida();
        registro.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        registro.setReceta(receta);
        registro.setDescripcionLibre(request.descripcionLibre() == null || request.descripcionLibre().isBlank()
                ? null : request.descripcionLibre().trim());
        registro.setFecha(request.fecha());
        registro.setMomento(request.momento());
        registro.setRaciones(raciones);
        registro.setCreadoEn(LocalDateTime.now(clock));
        // Calorías: las de la receta por las raciones, o las indicadas a mano en una comida libre
        registro.setCalorias(receta != null
                ? receta.getCaloriasPorRacion().multiply(BigDecimal.valueOf(raciones)).setScale(2, RoundingMode.HALF_UP)
                : (request.caloriasManuales() != null ? request.caloriasManuales() : BigDecimal.ZERO));

        if (descontar) {
            descontarDeLaDespensa(usuarioId, receta, raciones);
        }
        RegistroComida guardado = registroRepository.save(registro);
        log.info("Usuario {} registra {} del {} (registro {})", usuarioId, request.momento(), request.fecha(), guardado.getId());
        return registroMapper.toResponse(guardado);
    }

    /** Resta las cantidades usadas sin bajar de cero; si llega a 0, el ingrediente sale de la despensa. */
    private void descontarDeLaDespensa(Long usuarioId, Receta receta, int raciones) {
        List<Long> ids = receta.getIngredientes().stream().map(ri -> ri.getIngrediente().getId()).toList();
        Map<Long, Despensa> despensa = despensaRepository.findByUsuarioIdAndIngredienteIdIn(usuarioId, ids).stream()
                .collect(Collectors.toMap(d -> d.getIngrediente().getId(), Function.identity()));
        BigDecimal factor = BigDecimal.valueOf(raciones);
        BigDecimal racionesReceta = BigDecimal.valueOf(receta.getRaciones());

        for (RecetaIngrediente ri : receta.getIngredientes()) {
            Despensa d = despensa.get(ri.getIngrediente().getId());
            if (d == null) {
                continue;
            }
            BigDecimal usado = ri.getCantidad().multiply(factor).divide(racionesReceta, 2, RoundingMode.HALF_UP);
            BigDecimal resto = d.getCantidad().subtract(usado).max(BigDecimal.ZERO);
            if (resto.compareTo(BigDecimal.ZERO) == 0) {
                despensaRepository.delete(d);
            } else {
                d.setCantidad(resto);
            }
        }
    }

    @Override
    public RegistroComidaResponse obtener(Long usuarioId, Long registroId) {
        RegistroComida registro = registroRepository.findById(registroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el registro con id " + registroId));
        if (!registro.getUsuario().getId().equals(usuarioId)) {
            throw new PermisoDenegadoException("Este registro no es tuyo");
        }
        return registroMapper.toResponse(registro);
    }

    // ------------------------------------------------------------------ semana

    @Override
    public SemanaResponse semana(Long usuarioId, LocalDate fecha) {
        LocalDate referencia = fecha != null ? fecha : LocalDate.now(clock);
        LocalDate lunes = referencia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domingo = lunes.plusDays(6);

        // Q5: calorías por día calculadas en la base de datos
        Map<LocalDate, ResumenDiaDto> resumen = registroRepository.resumenPorDia(usuarioId, lunes, domingo).stream()
                .collect(Collectors.toMap(ResumenDiaDto::fecha, Function.identity()));
        // Q1 + Q8: el detalle de cada comida (con su receta) en una consulta
        Map<LocalDate, List<RegistroComida>> porDia = registroRepository
                .findByUsuarioIdAndFechaBetweenOrderByFechaAsc(usuarioId, lunes, domingo).stream()
                .collect(Collectors.groupingBy(RegistroComida::getFecha));

        List<DiaSemanaResponse> dias = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < 7; i++) {
            LocalDate dia = lunes.plusDays(i);
            ResumenDiaDto r = resumen.get(dia);
            BigDecimal calorias = r != null ? r.calorias() : BigDecimal.ZERO;
            List<RegistroComida> registros = new ArrayList<>(porDia.getOrDefault(dia, List.of()));
            registros.sort(Comparator.comparing(RegistroComida::getMomento));   // desayuno, comida, cena
            String nombre = dia.getDayOfWeek().getDisplayName(TextStyle.FULL, ES);
            dias.add(new DiaSemanaResponse(dia, nombre, calorias, registroMapper.toResponseList(registros)));
            total = total.add(calorias);
        }
        return new SemanaResponse(lunes, domingo, total, dias);
    }

    // ------------------------------------------------------------------ tarea programada

    @Override
    @Transactional
    public int enviarResumenesSemanales() {
        LocalDate referencia = LocalDate.now(clock).minusWeeks(1);          // cae en la semana anterior
        LocalDate lunes = referencia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domingo = lunes.plusDays(6);

        int nuevos = 0;
        for (Long usuarioId : registroRepository.findUsuariosConRegistrosEnSemana(referencia)) {   // Q3
            BigDecimal calorias = registroRepository.caloriasDeLaSemana(usuarioId, referencia);    // Q3
            long comidas = registroRepository.countByUsuarioIdAndFechaBetween(usuarioId, lunes, domingo);
            String mensaje = "Resumen de la semana del " + lunes.format(FORMATO) + " al " + domingo.format(FORMATO)
                    + ": " + comidas + " comidas registradas y " + calorias.setScale(0, RoundingMode.HALF_UP) + " kcal en total.";
            // Idempotente: una sola notificación por persona y semana
            if (notificacionService.crearUnaVez(usuarioId, TipoNotificacion.RESUMEN_SEMANAL, mensaje,
                    TipoRecurso.SEMANA, null, "RESUMEN:" + lunes)) {
                nuevos++;
            }
        }
        log.info("Resumen semanal ({} - {}): {} notificaciones nuevas", lunes, domingo, nuevos);
        return nuevos;
    }
}
