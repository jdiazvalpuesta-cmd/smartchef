package es.safareyes.smartchef.dto.request;

import es.safareyes.smartchef.entity.Dificultad;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Actualización parcial: lo que viene a null no se modifica.
 * Si se envía "ingredientes" o "pasos", la lista COMPLETA sustituye a la anterior.
 */
public record RecetaUpdateRequest(
        @Size(min = 1, max = 150, message = "El título debe tener entre 1 y 150 caracteres")
        String titulo,

        @Size(min = 1, max = 2000, message = "La descripción debe tener entre 1 y 2000 caracteres")
        String descripcion,

        @Positive(message = "El tiempo de preparación debe ser mayor que 0")
        Integer tiempoPreparacion,

        @Min(value = 1, message = "Mínimo 1 ración")
        @Max(value = 12, message = "Máximo 12 raciones")
        Integer raciones,

        Dificultad dificultad,

        @Size(min = 1, max = 30, message = "Una receta debe tener entre 1 y 30 ingredientes")
        @Valid
        List<RecetaIngredienteRequest> ingredientes,

        @Size(min = 1, message = "Si envías pasos, debe haber al menos uno")
        @PasosConsecutivos
        @Valid
        List<PasoRequest> pasos
) {
}
