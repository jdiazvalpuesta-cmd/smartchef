package es.safareyes.smartchef.dto.request;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Si "ingredienteIds" viene vacío o ausente, se usa la despensa (sin caducados).
 * Si no se indica ningún filtro de preferencias, se aplican las del perfil.
 */
public record BusquedaPorIngredientesRequest(
        @Size(max = 100, message = "Máximo 100 ingredientes")
        List<Long> ingredienteIds,
        Boolean vegetariana,
        Boolean sinGluten,
        Boolean rapida,
        Boolean economica
) {
}
