package es.safareyes.smartchef.dto.response;

/** Proyección por record: se construye con SELECT new ... en JPQL (Q5). */
public record RecetaPopularResponse(
        Long recetaId,
        String titulo,
        Long total
) {
}
