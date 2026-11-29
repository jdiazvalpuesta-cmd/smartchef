package es.safareyes.smartchef.storage;

/** Metadatos del fichero guardado en disco (lo único que se persiste en la base de datos). */
public record ArchivoAlmacenado(
        String clave,
        String nombreOriginal,
        String tipoContenido,
        long tamano
) {
}
