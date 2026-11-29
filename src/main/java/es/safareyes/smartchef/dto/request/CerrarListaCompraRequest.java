package es.safareyes.smartchef.dto.request;

import java.util.List;

/** Ids de las líneas compradas. Si se omite el cuerpo, se consideran compradas todas las líneas. */
public record CerrarListaCompraRequest(
        List<Long> lineasCompradasIds
) {
}
