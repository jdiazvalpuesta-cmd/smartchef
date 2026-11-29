package es.safareyes.smartchef.dto.response;

public record RecetaEnColeccionResponse(
        Long recetaId,
        String titulo,
        Long fotoPortadaId,
        boolean retirada
) {
}
