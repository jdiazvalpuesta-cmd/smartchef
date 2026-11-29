package es.safareyes.smartchef.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ListaCompraDesdeRecetaRequest(
        @NotNull(message = "El id de la receta es obligatorio")
        Long recetaId,

        @NotNull(message = "El número de raciones es obligatorio")
        @Min(value = 1, message = "Mínimo 1 ración")
        @Max(value = 12, message = "Máximo 12 raciones")
        Integer raciones
) {
}
