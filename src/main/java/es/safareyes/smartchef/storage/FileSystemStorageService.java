package es.safareyes.smartchef.storage;

import es.safareyes.smartchef.config.StorageProperties;
import es.safareyes.smartchef.exception.FicheroNoValidoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.exception.TipoFicheroNoPermitidoException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class FileSystemStorageService implements StorageService {

    private static final Map<String, String> EXTENSION_POR_TIPO = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final Path raiz;

    public FileSystemStorageService(StorageProperties propiedades) {
        this.raiz = Paths.get(propiedades.dir()).toAbsolutePath().normalize();
    }

    @PostConstruct
    void iniciar() {
        try {
            Files.createDirectories(raiz);
            log.info("Carpeta de ficheros: {}", raiz);
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede crear la carpeta de ficheros " + raiz, e);
        }
    }

    @Override
    public ArchivoAlmacenado guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new FicheroNoValidoException("El fichero está vacío o no se ha enviado");
        }
        String tipo = archivo.getContentType() == null ? "" : archivo.getContentType().toLowerCase(Locale.ROOT);
        String extensionTipo = EXTENSION_POR_TIPO.get(tipo);
        if (extensionTipo == null) {
            throw new TipoFicheroNoPermitidoException("Solo se admiten imágenes image/jpeg, image/png e image/webp");
        }
        String nombreOriginal = limpiarNombre(archivo.getOriginalFilename());
        if (!extensionCoincide(nombreOriginal, tipo)) {
            throw new TipoFicheroNoPermitidoException("La extensión del fichero no corresponde a un jpg, png o webp válido");
        }
        byte[] cabecera;
        try (InputStream in = archivo.getInputStream()) {
            cabecera = in.readNBytes(12);
        } catch (IOException e) {
            throw new FicheroNoValidoException("No se puede leer el fichero");
        }
        if (!contenidoCoincide(cabecera, tipo)) {
            throw new TipoFicheroNoPermitidoException("El contenido del fichero no es una imagen " + tipo);
        }

        String clave = UUID.randomUUID() + "." + extensionTipo;   // nunca el nombre original
        Path destino = resolver(clave);
        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede guardar el fichero", e);
        }
        log.info("Fichero guardado: {} ({} bytes)", clave, archivo.getSize());
        return new ArchivoAlmacenado(clave, nombreOriginal, tipo, archivo.getSize());
    }

    @Override
    public Resource cargar(String clave) {
        try {
            Path ruta = resolver(clave);
            Resource recurso = new UrlResource(ruta.toUri());
            if (!recurso.exists() || !recurso.isReadable()) {
                throw new RecursoNoEncontradoException("El fichero de la foto no está disponible");
            }
            return recurso;
        } catch (MalformedURLException e) {
            throw new RecursoNoEncontradoException("El fichero de la foto no está disponible");
        }
    }

    @Override
    public void borrar(String clave) {
        try {
            Files.deleteIfExists(resolver(clave));
            log.info("Fichero borrado: {}", clave);
        } catch (IOException e) {
            log.warn("No se ha podido borrar el fichero {}: {}", clave, e.getMessage());
        }
    }

    @Override
    public boolean existe(String clave) {
        return Files.exists(resolver(clave));
    }

    @Override
    public void guardarMarcador(String clave, byte[] contenido) {
        try {
            Files.write(resolver(clave), contenido);
        } catch (IOException e) {
            log.warn("No se ha podido crear el fichero de ejemplo {}: {}", clave, e.getMessage());
        }
    }

    // ---------- utilidades ----------

    /** Resuelve la clave dentro de la carpeta raíz y evita que escape de ella (path traversal). */
    private Path resolver(String clave) {
        Path ruta = raiz.resolve(clave).normalize();
        if (!ruta.startsWith(raiz)) {
            throw new FicheroNoValidoException("Clave de fichero no válida");
        }
        return ruta;
    }

    private String limpiarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "imagen";
        }
        String soloNombre = Paths.get(nombre.replace('\\', '/')).getFileName().toString();
        return soloNombre.length() > 200 ? soloNombre.substring(soloNombre.length() - 200) : soloNombre;
    }

    private boolean extensionCoincide(String nombre, String tipo) {
        int punto = nombre.lastIndexOf('.');
        if (punto < 0) {
            return false;
        }
        String extension = nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
        return switch (tipo) {
            case "image/jpeg" -> extension.equals("jpg") || extension.equals("jpeg");
            case "image/png" -> extension.equals("png");
            case "image/webp" -> extension.equals("webp");
            default -> false;
        };
    }

    /** Comprueba los "números mágicos" para no fiarse solo de lo que declara el cliente. */
    private boolean contenidoCoincide(byte[] c, String tipo) {
        return switch (tipo) {
            case "image/jpeg" -> c.length >= 3 && (c[0] & 0xFF) == 0xFF && (c[1] & 0xFF) == 0xD8 && (c[2] & 0xFF) == 0xFF;
            case "image/png" -> c.length >= 8 && (c[0] & 0xFF) == 0x89 && c[1] == 'P' && c[2] == 'N' && c[3] == 'G';
            case "image/webp" -> c.length >= 12 && c[0] == 'R' && c[1] == 'I' && c[2] == 'F' && c[3] == 'F'
                    && c[8] == 'W' && c[9] == 'E' && c[10] == 'B' && c[11] == 'P';
            default -> false;
        };
    }
}
