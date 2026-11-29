package es.safareyes.smartchef.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record RecetaSugeridaResponse(
        RecetaResumenResponse receta,
        int ingredientesTotales,
        int ingredientesDisponibles,
        BigDecimal porcentajeCoincidencia,
        List<RecetaIngredienteResponse> faltantes
) {
}
