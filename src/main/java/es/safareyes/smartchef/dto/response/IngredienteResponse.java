package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.UnidadMedida;

import java.math.BigDecimal;

public record IngredienteResponse(
        Long id,
        String nombre,
        UnidadMedida unidad,
        BigDecimal caloriasPorUnidad,
        BigDecimal precioPorUnidad,
        boolean vegetariano,
        boolean sinGluten
) {
}
