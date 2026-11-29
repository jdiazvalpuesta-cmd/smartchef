package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.DespensaUpsertRequest;
import es.safareyes.smartchef.dto.response.DespensaItemResponse;

import java.util.List;
import java.util.Optional;

public interface DespensaService {

    List<DespensaItemResponse> listar(Long usuarioId);

    /** Añade o actualiza. Con cantidad 0 elimina el ingrediente y devuelve Optional vacío. */
    Optional<DespensaItemResponse> guardar(Long usuarioId, Long ingredienteId, DespensaUpsertRequest request);
}
