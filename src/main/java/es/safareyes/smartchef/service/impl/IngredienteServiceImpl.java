package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.IngredienteRequest;
import es.safareyes.smartchef.dto.request.IngredienteUpdateRequest;
import es.safareyes.smartchef.dto.response.IngredienteResponse;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.entity.Ingrediente;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.exception.ConflictoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.mapper.IngredienteMapper;
import es.safareyes.smartchef.repository.IngredienteRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.service.IngredienteService;
import es.safareyes.smartchef.service.RecetaCalculadora;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngredienteServiceImpl implements IngredienteService {

    private final IngredienteRepository ingredienteRepository;
    private final RecetaRepository recetaRepository;
    private final IngredienteMapper ingredienteMapper;
    private final RecetaCalculadora calculadora;

    @Override
    public PageResponse<IngredienteResponse> buscar(String texto, Pageable pageable) {
        String filtro = texto == null ? "" : texto.trim();
        return PageResponse.de(ingredienteRepository.findByNombreContainingIgnoreCase(filtro, pageable)
                .map(ingredienteMapper::toResponse));
    }

    @Override
    public IngredienteResponse obtener(Long id) {
        return ingredienteMapper.toResponse(cargar(id));
    }

    @Override
    @Transactional
    public IngredienteResponse crear(IngredienteRequest request) {
        if (ingredienteRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ConflictoException("Ya existe un ingrediente llamado " + request.nombre());
        }
        Ingrediente ingrediente = ingredienteMapper.toEntity(request);
        ingrediente.setNombre(request.nombre().trim());
        Ingrediente guardado = ingredienteRepository.save(ingrediente);
        log.info("Ingrediente creado: {} (id {})", guardado.getNombre(), guardado.getId());
        return ingredienteMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public IngredienteResponse actualizar(Long id, IngredienteUpdateRequest request) {
        Ingrediente ingrediente = cargar(id);
        if (request.nombre() != null && !request.nombre().equalsIgnoreCase(ingrediente.getNombre())
                && ingredienteRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ConflictoException("Ya existe un ingrediente llamado " + request.nombre());
        }
        ingredienteMapper.actualizar(request, ingrediente);
        ingredienteRepository.flush();

        // Coste, calorías y preferencias de las recetas dependen de este ingrediente (RN-02)
        List<Receta> afectadas = recetaRepository.findConIngrediente(id);
        afectadas.forEach(calculadora::recalcular);
        log.info("Ingrediente {} actualizado; recalculadas {} recetas", id, afectadas.size());
        return ingredienteMapper.toResponse(ingrediente);
    }

    private Ingrediente cargar(Long id) {
        return ingredienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el ingrediente con id " + id));
    }
}
