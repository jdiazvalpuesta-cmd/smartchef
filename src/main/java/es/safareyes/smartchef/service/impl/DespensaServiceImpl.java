package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.DespensaUpsertRequest;
import es.safareyes.smartchef.dto.response.DespensaItemResponse;
import es.safareyes.smartchef.entity.Despensa;
import es.safareyes.smartchef.entity.Ingrediente;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.mapper.DespensaMapper;
import es.safareyes.smartchef.repository.DespensaRepository;
import es.safareyes.smartchef.repository.IngredienteRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.DespensaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DespensaServiceImpl implements DespensaService {

    private final DespensaRepository despensaRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final DespensaMapper despensaMapper;

    @Override
    public List<DespensaItemResponse> listar(Long usuarioId) {
        // Propiedad del recurso: solo se consulta la despensa de la persona autenticada
        return despensaMapper.toResponseList(despensaRepository.findByUsuarioIdOrderByFechaCaducidadAsc(usuarioId));
    }

    @Override
    @Transactional
    public Optional<DespensaItemResponse> guardar(Long usuarioId, Long ingredienteId, DespensaUpsertRequest request) {
        Optional<Despensa> existente = despensaRepository.findByUsuarioIdAndIngredienteId(usuarioId, ingredienteId);

        // Cantidad 0: se elimina de la despensa
        if (request.cantidad().compareTo(BigDecimal.ZERO) == 0) {
            existente.ifPresent(d -> {
                despensaRepository.delete(d);
                log.info("Usuario {} elimina el ingrediente {} de su despensa", usuarioId, ingredienteId);
            });
            return Optional.empty();
        }

        Despensa despensa = existente.orElseGet(() -> {
            Ingrediente ingrediente = ingredienteRepository.findById(ingredienteId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe el ingrediente con id " + ingredienteId));
            Despensa nueva = new Despensa();
            nueva.setUsuario(usuarioRepository.getReferenceById(usuarioId));
            nueva.setIngrediente(ingrediente);
            return nueva;
        });
        despensa.setCantidad(request.cantidad());
        despensa.setFechaCaducidad(request.fechaCaducidad());
        Despensa guardada = despensaRepository.save(despensa);
        log.info("Usuario {} guarda {} del ingrediente {} en su despensa", usuarioId, request.cantidad(), ingredienteId);
        return Optional.of(despensaMapper.toResponse(guardada));
    }
}
