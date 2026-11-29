package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.UnidadMedida;

import java.math.BigDecimal;

public record LineaListaCompraResponse(
        Long id,
        Long ingredienteId,
        String nombre,
        UnidadMedida unidad,
        BigDecimal cantidad,
        boolean comprada
) {
}
