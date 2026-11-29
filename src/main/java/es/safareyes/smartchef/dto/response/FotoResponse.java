package es.safareyes.smartchef.dto.response;

/** Nunca incluye la clave ni la ruta del fichero en disco. */
public record FotoResponse(
        Long id,
        String nombreOriginal,
        String tipoContenido,
        Long tamano,
        Integer orden,
        boolean portada,
        String url
) {
}
