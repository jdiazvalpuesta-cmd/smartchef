package es.safareyes.smartchef.dto.request;

import es.safareyes.smartchef.entity.UnidadMedida;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record IngredienteRequest(
        @NotBlank(message = "El nombre del ingrediente es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotNull(message = "La unidad es obligatoria (GRAMOS, MILILITROS o UNIDADES)")
        UnidadMedida unidad,

        @NotNull(message = "Las calorías por unidad son obligatorias")
        @PositiveOrZero(message = "Las calorías no pueden ser negativas")
        BigDecimal caloriasPorUnidad,

        @NotNull(message = "El precio por unidad es obligatorio")
        @PositiveOrZero(message = "El precio no puede ser negativo")
        BigDecimal precioPorUnidad,

        @NotNull(message = "Indica si es apto para vegetarianos")
        Boolean vegetariano,

        @NotNull(message = "Indica si contiene gluten")
        Boolean sinGluten
) {
}
