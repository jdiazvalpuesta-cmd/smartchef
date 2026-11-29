package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.response.ColeccionResponse;
import es.safareyes.smartchef.entity.Coleccion;
import es.safareyes.smartchef.entity.ColeccionReceta;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.exception.ReglaNegocioException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.mapper.ColeccionMapper;
import es.safareyes.smartchef.repository.ColeccionRecetaRepository;
import es.safareyes.smartchef.repository.ColeccionRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.ColeccionService;
import es.safareyes.smartchef.service.ReglasNegocio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ColeccionServiceImpl implements ColeccionService {

    private final ColeccionRepository coleccionRepository;
    private final ColeccionRecetaRepository coleccionRecetaRepository;
    private final RecetaRepository recetaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ColeccionMapper coleccionMapper;
    private final Clock clock;

    @Override
    public List<ColeccionResponse> listar(Long usuarioId) {
        return coleccionMapper.toResponseList(
                coleccionRepository.findByUsuarioIdOrderByFavoritasDescNombreAsc(usuarioId));
    }

    @Override
    @Transactional
    public ColeccionResponse guardarReceta(Long usuarioId, String nombre, Long recetaId) {
        String nombreLimpio = limpiarNombre(nombre);
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + recetaId));
        if (!receta.isActiva()) {
            throw new ReglaNegocioException("No se puede guardar una receta retirada en una colección");
        }

        // La crea si no existe (sin distinguir mayúsculas)
        Coleccion coleccion = coleccionRepository.findByUsuarioIdAndNombreIgnoreCase(usuarioId, nombreLimpio)
                .orElseGet(() -> crearColeccion(usuarioId, nombreLimpio, false));

        // RN-08: sin recetas repetidas; la operación es idempotente
        if (!coleccionRecetaRepository.existsByColeccionIdAndRecetaId(coleccion.getId(), recetaId)) {
            ColeccionReceta union = new ColeccionReceta();
            union.setColeccion(coleccion);
            union.setReceta(receta);
            union.setAgregadaEn(LocalDateTime.now(clock));
            coleccion.getRecetas().add(union);
            coleccionRecetaRepository.save(union);
            log.info("Usuario {} guarda la receta {} en la colección '{}'", usuarioId, recetaId, coleccion.getNombre());
        }
        return coleccionMapper.toResponse(coleccion);
    }

    @Override
    @Transactional
    public ColeccionResponse quitarReceta(Long usuarioId, String nombre, Long recetaId) {
        Coleccion coleccion = buscar(usuarioId, nombre);
        coleccion.getRecetas().removeIf(cr -> cr.getReceta().getId().equals(recetaId));
        return coleccionMapper.toResponse(coleccion);
    }

    @Override
    @Transactional
    public void borrar(Long usuarioId, String nombre) {
        Coleccion coleccion = buscar(usuarioId, nombre);
        if (coleccion.isFavoritas()) {
            throw new ReglaNegocioException("La colección «Favoritas» no se puede borrar");
        }
        coleccionRepository.delete(coleccion);
        log.info("Usuario {} borra la colección '{}'", usuarioId, coleccion.getNombre());
    }

    @Override
    @Transactional
    public void crearFavoritas(Long usuarioId) {
        crearColeccion(usuarioId, ReglasNegocio.NOMBRE_FAVORITAS, true);
    }

    // ---------- auxiliares ----------

    private Coleccion buscar(Long usuarioId, String nombre) {
        return coleccionRepository.findByUsuarioIdAndNombreIgnoreCase(usuarioId, limpiarNombre(nombre))
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes ninguna colección llamada '" + nombre + "'"));
    }

    private Coleccion crearColeccion(Long usuarioId, String nombre, boolean favoritas) {
        Coleccion c = new Coleccion();
        c.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        c.setNombre(nombre);
        c.setFavoritas(favoritas);
        c.setCreadaEn(LocalDateTime.now(clock));
        return coleccionRepository.save(c);
    }

    private String limpiarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.isEmpty() || limpio.length() > 100) {
            throw new ReglaNegocioException("El nombre de la colección debe tener entre 1 y 100 caracteres");
        }
        return limpio;
    }
}
