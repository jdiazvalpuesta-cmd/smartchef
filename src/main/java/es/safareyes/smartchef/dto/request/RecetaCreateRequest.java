package es.safareyes.smartchef.dto.request;

import es.safareyes.smartchef.entity.Dificultad;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecetaCreateRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede superar los 150 caracteres")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres")
        String descripcion,

        @NotNull(message = "El tiempo de preparación es obligatorio")
        @Positive(message = "El tiempo de preparación debe ser mayor que 0")
        Integer tiempoPreparacion,

        @NotNull(message = "El número de raciones es obligatorio")
        @Min(value = 1, message = "Mínimo 1 ración")
        @Max(value = 12, message = "Máximo 12 raciones")
        Integer raciones,

        @NotNull(message = "La dificultad es obligatoria (FACIL, MEDIA o DIFICIL)")
        Dificultad dificultad,

        @NotEmpty(message = "La receta debe tener al menos un ingrediente")
        @Size(max = 30, message = "Una receta puede tener como máximo 30 ingredientes")
        @Valid
        List<RecetaIngredienteRequest> ingredientes,

        @NotEmpty(message = "La receta debe tener al menos un paso")
        @PasosConsecutivos
        @Valid
        List<PasoRequest> pasos
) {
}
