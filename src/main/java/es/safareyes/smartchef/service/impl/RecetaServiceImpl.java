package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.PasoRequest;
import es.safareyes.smartchef.dto.request.RecetaCreateRequest;
import es.safareyes.smartchef.dto.request.RecetaFiltro;
import es.safareyes.smartchef.dto.request.RecetaIngredienteRequest;
import es.safareyes.smartchef.dto.request.RecetaUpdateRequest;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.dto.response.RecetaDetalleResponse;
import es.safareyes.smartchef.dto.response.RecetaResumenResponse;
import es.safareyes.smartchef.entity.Ingrediente;
import es.safareyes.smartchef.entity.Paso;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import es.safareyes.smartchef.entity.TipoNotificacion;
import es.safareyes.smartchef.entity.TipoPreferencia;
import es.safareyes.smartchef.entity.TipoRecurso;
import es.safareyes.smartchef.exception.PermisoDenegadoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.exception.ReglaNegocioException;
import es.safareyes.smartchef.mapper.RecetaMapper;
import es.safareyes.smartchef.repository.ColeccionRecetaRepository;
import es.safareyes.smartchef.repository.IngredienteRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.NotificacionService;
import es.safareyes.smartchef.service.RecetaCalculadora;
import es.safareyes.smartchef.service.RecetaService;
import es.safareyes.smartchef.service.RecetaSpecifications;
import es.safareyes.smartchef.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecetaServiceImpl implements RecetaService {

    private final RecetaRepository recetaRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ColeccionRecetaRepository coleccionRecetaRepository;
    private final RecetaMapper recetaMapper;
    private final RecetaCalculadora calculadora;
    private final UsuarioService usuarioService;
    private final NotificacionService notificacionService;

    // ------------------------------------------------------------------ consulta

    @Override
    public PageResponse<RecetaResumenResponse> buscar(RecetaFiltro filtro, Pageable pageable, UsuarioPrincipal usuario) {
        Boolean vegetariana = filtro.vegetariana();
        Boolean sinGluten = filtro.sinGluten();
        Boolean rapida = filtro.rapida();
        Boolean economica = filtro.economica();

        // RN-03: sin filtros de preferencias en la petición, se aplican los guardados en el perfil
        boolean sinFiltrosExplicitos = vegetariana == null && sinGluten == null && rapida == null && economica == null;
        if (usuario != null && sinFiltrosExplicitos && !Boolean.TRUE.equals(filtro.ignorarPreferencias())) {
            Set<TipoPreferencia> guardadas = usuarioService.preferenciasDe(usuario.getId());
            vegetariana = guardadas.contains(TipoPreferencia.VEGETARIANA) ? Boolean.TRUE : null;
            sinGluten = guardadas.contains(TipoPreferencia.SIN_GLUTEN) ? Boolean.TRUE : null;
            rapida = guardadas.contains(TipoPreferencia.RAPIDA) ? Boolean.TRUE : null;
            economica = guardadas.contains(TipoPreferencia.ECONOMICA) ? Boolean.TRUE : null;
            log.debug("Aplicadas las preferencias guardadas del usuario {}: {}", usuario.getId(), guardadas);
        }

        // Q7: filtros opcionales y combinables
        Specification<Receta> spec = Specification.where(RecetaSpecifications.visibleEnCatalogo())
                .and(RecetaSpecifications.combinar(List.of(
                        nullSafe(RecetaSpecifications.tituloContiene(filtro.texto())),
                        nullSafe(RecetaSpecifications.conDificultad(filtro.dificultad())),
                        nullSafe(RecetaSpecifications.tiempoMaximo(filtro.tiempoMax())),
                        nullSafe(RecetaSpecifications.caloriasMaximas(filtro.caloriasMax())),
                        nullSafe(RecetaSpecifications.usaIngrediente(filtro.ingredienteId())),
                        nullSafe(RecetaSpecifications.vegetariana(vegetariana)),
                        nullSafe(RecetaSpecifications.sinGluten(sinGluten)),
                        nullSafe(RecetaSpecifications.rapida(rapida)),
                        nullSafe(RecetaSpecifications.economica(economica)))));

        return PageResponse.de(recetaRepository.findAll(spec, pageable).map(recetaMapper::toResumen));
    }

    /** Specification.allOf admite elementos null, pero List.of no: los sustituimos por una condición vacía. */
    private Specification<Receta> nullSafe(Specification<Receta> spec) {
        return spec != null ? spec : (root, query, cb) -> cb.conjunction();
    }

    @Override
    public RecetaDetalleResponse obtener(Long id, UsuarioPrincipal usuario) {
        Receta receta = cargarDetalle(id);
        // Una receta retirada solo la ven su autor y los administradores
        if (!receta.isActiva() && !puedeGestionar(receta, usuario)) {
            throw new RecursoNoEncontradoException("No existe la receta con id " + id);
        }
        return recetaMapper.toDetalle(receta);
    }

    // ------------------------------------------------------------------ escritura

    @Override
    @Transactional
    public RecetaDetalleResponse crear(RecetaCreateRequest request, UsuarioPrincipal usuario) {
        Map<Long, Ingrediente> ingredientes = cargarIngredientes(request.ingredientes());

        Receta receta = recetaMapper.toEntity(request);
        receta.setAutor(usuarioRepository.getReferenceById(usuario.getId()));
        receta.setActiva(true);
        aplicarIngredientes(receta, request.ingredientes(), ingredientes);
        aplicarPasos(receta, request.pasos());
        calculadora.recalcular(receta);          // RN-02

        Receta guardada = recetaRepository.save(receta);
        log.info("Receta '{}' creada (id {}) por el usuario {}", guardada.getTitulo(), guardada.getId(), usuario.getId());
        return recetaMapper.toDetalle(guardada);
    }

    @Override
    @Transactional
    public RecetaDetalleResponse actualizar(Long id, RecetaUpdateRequest request, UsuarioPrincipal usuario) {
        Receta receta = cargarDetalle(id);
        comprobarPropiedad(receta, usuario);     // RN-10

        recetaMapper.actualizar(request, receta);

        // Se reemplaza la lista completa. Se hace flush entre el borrado y el alta para que Hibernate
        // elimine primero las filas antiguas (si no, chocarían con las restricciones UNIQUE).
        if (request.ingredientes() != null) {
            Map<Long, Ingrediente> ingredientes = cargarIngredientes(request.ingredientes());
            receta.getIngredientes().clear();
            recetaRepository.flush();
            aplicarIngredientes(receta, request.ingredientes(), ingredientes);
        }
        if (request.pasos() != null) {
            receta.getPasos().clear();
            recetaRepository.flush();
            aplicarPasos(receta, request.pasos());
        }
        calculadora.recalcular(receta);

        Receta guardada = recetaRepository.save(receta);
        log.info("Receta {} modificada por el usuario {}", id, usuario.getId());
        return recetaMapper.toDetalle(guardada);
    }

    @Override
    @Transactional
    public void retirar(Long id, UsuarioPrincipal usuario) {
        Receta receta = cargarDetalle(id);
        comprobarPropiedad(receta, usuario);     // RN-10
        if (!receta.isActiva()) {
            return;                              // ya estaba retirada: operación idempotente
        }
        receta.setActiva(false);                 // baja lógica (RN-09)
        log.info("Receta {} retirada por el usuario {}", id, usuario.getId());

        // Aviso a quien la tenía en alguna colección (una sola vez por persona)
        for (Long usuarioId : coleccionRecetaRepository.findUsuarioIdsConRecetaGuardada(id)) {
            notificacionService.crearUnaVez(usuarioId, TipoNotificacion.RECETA_RETIRADA,
                    "La receta «" + receta.getTitulo() + "» de tus colecciones ha sido retirada.",
                    TipoRecurso.RECETA, id, "RETIRADA:" + id);
        }
    }

    // ------------------------------------------------------------------ auxiliares

    private Receta cargarDetalle(Long id) {
        return recetaRepository.findDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + id));
    }

    private boolean puedeGestionar(Receta receta, UsuarioPrincipal usuario) {
        return usuario != null && (usuario.esAdmin() || receta.getAutor().getId().equals(usuario.getId()));
    }

    /** RN-10: solo el chef autor o un administrador pueden modificar o retirar la receta (403). */
    private void comprobarPropiedad(Receta receta, UsuarioPrincipal usuario) {
        if (!puedeGestionar(receta, usuario)) {
            throw new PermisoDenegadoException("Solo el chef autor o un administrador puede modificar esta receta");
        }
    }

    private Map<Long, Ingrediente> cargarIngredientes(List<RecetaIngredienteRequest> lineas) {
        Set<Long> ids = new HashSet<>();
        for (RecetaIngredienteRequest linea : lineas) {
            if (!ids.add(linea.ingredienteId())) {
                throw new ReglaNegocioException("El ingrediente " + linea.ingredienteId() + " está repetido en la receta");
            }
        }
        Map<Long, Ingrediente> encontrados = ingredienteRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Ingrediente::getId, Function.identity()));
        for (Long id : ids) {
            if (!encontrados.containsKey(id)) {
                throw new RecursoNoEncontradoException("No existe el ingrediente con id " + id);
            }
        }
        return encontrados;
    }

    private void aplicarIngredientes(Receta receta, List<RecetaIngredienteRequest> lineas, Map<Long, Ingrediente> catalogo) {
        List<RecetaIngrediente> nuevas = new ArrayList<>(recetaMapper.toRecetaIngredientes(lineas));
        for (RecetaIngrediente linea : nuevas) {
            // El mapper solo rellenó el id del ingrediente: lo sustituimos por la entidad real
            linea.setIngrediente(catalogo.get(linea.getIngrediente().getId()));
            linea.setReceta(receta);
            receta.getIngredientes().add(linea);
        }
    }

    private void aplicarPasos(Receta receta, List<PasoRequest> pasos) {
        List<Paso> nuevos = new ArrayList<>(recetaMapper.toPasos(pasos));
        nuevos.sort((a, b) -> a.getNumero().compareTo(b.getNumero()));
        for (Paso paso : nuevos) {
            paso.setReceta(receta);
            receta.getPasos().add(paso);
        }
    }
}
