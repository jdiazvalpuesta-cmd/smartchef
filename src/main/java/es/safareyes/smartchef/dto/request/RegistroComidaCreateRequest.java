package es.safareyes.smartchef.dto.request;

import es.safareyes.smartchef.entity.MomentoComida;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@RecetaODescripcion
public record RegistroComidaCreateRequest(
        @NotNull(message = "La fecha es obligatoria")
        @PastOrPresent(message = "No se pueden registrar comidas en fechas futuras")
        LocalDate fecha,

        @NotNull(message = "El momento es obligatorio (DESAYUNO, COMIDA o CENA)")
        MomentoComida momento,

        Long recetaId,

        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        String descripcionLibre,

        @PositiveOrZero(message = "Las calorías no pueden ser negativas")
        BigDecimal caloriasManuales,

        @Min(value = 1, message = "Mínimo 1 ración")
        @Max(value = 12, message = "Máximo 12 raciones")
        Integer raciones,

        Boolean descontarDespensa
) {
}
