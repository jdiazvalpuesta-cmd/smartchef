package es.safareyes.smartchef.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RecetaIngredienteRequest(
        @NotNull(message = "El id del ingrediente es obligatorio")
        Long ingredienteId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que 0")
        BigDecimal cantidad
) {
}
