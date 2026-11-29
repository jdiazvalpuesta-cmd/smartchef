package es.safareyes.smartchef.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/** Único punto que toca el disco: ni los controladores ni los servicios de negocio manejan rutas. */
public interface StorageService {

    /** Valida (tipo, extensión y contenido) y guarda la imagen con un nombre UUID. */
    ArchivoAlmacenado guardar(MultipartFile archivo);

    Resource cargar(String clave);

    void borrar(String clave);

    boolean existe(String clave);

    /** Escribe un fichero con una clave concreta (solo para las imágenes de las recetas de ejemplo). */
    void guardarMarcador(String clave, byte[] contenido);
}
