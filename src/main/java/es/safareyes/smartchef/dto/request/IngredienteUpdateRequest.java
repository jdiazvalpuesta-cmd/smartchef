package es.safareyes.smartchef.dto.request;

import es.safareyes.smartchef.entity.UnidadMedida;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Actualización parcial: los campos a null no se modifican. */
public record IngredienteUpdateRequest(
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,
        UnidadMedida unidad,
        @PositiveOrZero(message = "Las calorías no pueden ser negativas")
        BigDecimal caloriasPorUnidad,
        @PositiveOrZero(message = "El precio no puede ser negativo")
        BigDecimal precioPorUnidad,
        Boolean vegetariano,
        Boolean sinGluten
) {
}
