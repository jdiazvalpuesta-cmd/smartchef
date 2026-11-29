package es.safareyes.smartchef.dto.response;

import java.util.List;

public record ColeccionResponse(
        Long id,
        String nombre,
        boolean favoritas,
        List<RecetaEnColeccionResponse> recetas
) {
}
