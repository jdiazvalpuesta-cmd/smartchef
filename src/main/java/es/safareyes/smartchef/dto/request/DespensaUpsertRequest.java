package es.safareyes.smartchef.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespensaUpsertRequest(
        @NotNull(message = "La cantidad es obligatoria (0 para eliminar el ingrediente de la despensa)")
        @PositiveOrZero(message = "La cantidad no puede ser negativa")
        BigDecimal cantidad,

        LocalDate fechaCaducidad
) {
}
