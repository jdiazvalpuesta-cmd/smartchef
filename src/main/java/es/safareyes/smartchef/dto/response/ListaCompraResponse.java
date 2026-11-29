package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.EstadoLista;

import java.time.LocalDateTime;
import java.util.List;

public record ListaCompraResponse(
        Long id,
        EstadoLista estado,
        LocalDateTime creadaEn,
        LocalDateTime cerradaEn,
        List<LineaListaCompraResponse> lineas
) {
}
