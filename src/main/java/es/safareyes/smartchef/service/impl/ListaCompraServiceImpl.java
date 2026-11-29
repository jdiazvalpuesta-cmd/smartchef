package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.CerrarListaCompraRequest;
import es.safareyes.smartchef.dto.request.ListaCompraDesdeRecetaRequest;
import es.safareyes.smartchef.dto.response.ListaCompraResponse;
import es.safareyes.smartchef.entity.Despensa;
import es.safareyes.smartchef.entity.EstadoLista;
import es.safareyes.smartchef.entity.LineaListaCompra;
import es.safareyes.smartchef.entity.ListaCompra;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import es.safareyes.smartchef.entity.TipoNotificacion;
import es.safareyes.smartchef.entity.TipoRecurso;
import es.safareyes.smartchef.exception.PermisoDenegadoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.exception.ReglaNegocioException;
import es.safareyes.smartchef.mapper.ListaCompraMapper;
import es.safareyes.smartchef.repository.DespensaRepository;
import es.safareyes.smartchef.repository.LineaListaCompraRepository;
import es.safareyes.smartchef.repository.ListaCompraRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.ListaCompraService;
import es.safareyes.smartchef.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
public class ListaCompraServiceImpl implements ListaCompraService {

    private final ListaCompraRepository listaRepository;
    private final LineaListaCompraRepository lineaRepository;
    private final RecetaRepository recetaRepository;
    private final DespensaRepository despensaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ListaCompraMapper listaMapper;
    private final NotificacionService notificacionService;
    private final Clock clock;

    // ------------------------------------------------------------------ RN-05

    @Override
    @Transactional
    public ListaCompraResponse anadirDesdeReceta(Long usuarioId, ListaCompraDesdeRecetaRequest request) {
        Receta receta = recetaRepository.findDetalleById(request.recetaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + request.recetaId()));
        if (!receta.isActiva()) {
            throw new ReglaNegocioException("No se puede generar una lista de la compra con una receta retirada");
        }

        // Lo que ya tengo en casa (sin contar lo caducado)
        LocalDate hoy = LocalDate.now(clock);
        Set<Long> idsIngredientes = receta.getIngredientes().stream()
                .map(ri -> ri.getIngrediente().getId()).collect(Collectors.toSet());
        Map<Long, BigDecimal> enCasa = despensaRepository.findByUsuarioIdAndIngredienteIdIn(usuarioId, idsIngredientes).stream()
                .filter(d -> d.getFechaCaducidad() == null || !d.getFechaCaducidad().isBefore(hoy))
                .collect(Collectors.toMap(d -> d.getIngrediente().getId(), Despensa::getCantidad));

        // Una única lista abierta por persona: se reutiliza o se crea
        ListaCompra lista = listaRepository.findByUsuarioIdAndEstado(usuarioId, EstadoLista.ABIERTA)
                .orElseGet(() -> nuevaLista(usuarioId));

        BigDecimal raciones = BigDecimal.valueOf(request.raciones());
        BigDecimal racionesReceta = BigDecimal.valueOf(receta.getRaciones());
        int lineasTocadas = 0;
        for (RecetaIngrediente ri : receta.getIngredientes()) {
            // 1) escalar a las raciones pedidas   2) restar lo que hay en la despensa   3) solo lo que falta
            BigDecimal necesaria = ri.getCantidad().multiply(raciones).divide(racionesReceta, 2, RoundingMode.HALF_UP);
            BigDecimal falta = necesaria.subtract(enCasa.getOrDefault(ri.getIngrediente().getId(), BigDecimal.ZERO));
            if (falta.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            // Agrupa por ingrediente: si ya estaba en la lista, suma la cantidad
            LineaListaCompra linea = lista.getLineas().stream()
                    .filter(l -> l.getIngrediente().getId().equals(ri.getIngrediente().getId()))
                    .findFirst()
                    .orElse(null);
            if (linea == null) {
                linea = new LineaListaCompra();
                linea.setLista(lista);
                linea.setIngrediente(ri.getIngrediente());
                linea.setCantidad(falta);
                linea.setComprada(false);
                lista.getLineas().add(linea);
            } else {
                linea.setCantidad(linea.getCantidad().add(falta));
            }
            lineasTocadas++;
        }

        ListaCompra guardada = listaRepository.save(lista);
        log.info("Lista {} del usuario {} actualizada con la receta {} ({} raciones): {} líneas",
                guardada.getId(), usuarioId, receta.getId(), request.raciones(), lineasTocadas);
        if (lineasTocadas > 0) {
            notificacionService.crear(usuarioId, TipoNotificacion.LISTA_COMPRA_ACTUALIZADA,
                    "Tu lista de la compra se ha actualizado con «" + receta.getTitulo() + "».",
                    TipoRecurso.LISTA_COMPRA, guardada.getId());
        }
        return listaMapper.toResponse(guardada);
    }

    // ------------------------------------------------------------------ RN-06

    @Override
    @Transactional
    public ListaCompraResponse cerrar(Long usuarioId, Long listaId, CerrarListaCompraRequest request) {
        ListaCompra lista = cargarPropia(usuarioId, listaId);
        if (lista.getEstado() != EstadoLista.ABIERTA) {
            throw new ReglaNegocioException("La lista de la compra ya está cerrada");
        }

        Set<Long> idsLinea = lista.getLineas().stream().map(LineaListaCompra::getId).collect(Collectors.toSet());
        Set<Long> compradas = (request == null || request.lineasCompradasIds() == null)
                ? idsLinea                                   // sin cuerpo: se considera comprado todo
                : new HashSet<>(request.lineasCompradasIds());
        if (!idsLinea.containsAll(compradas)) {
            throw new ReglaNegocioException("Alguna de las líneas indicadas no pertenece a esta lista");
        }
        if (!compradas.isEmpty()) {
            lineaRepository.marcarCompradas(listaId, compradas);    // Q4
        }

        // El UPDATE masivo limpia el contexto de persistencia: se vuelve a cargar la lista
        ListaCompra recargada = listaRepository.findConLineasById(listaId).orElseThrow();
        LocalDate hoy = LocalDate.now(clock);
        List<LineaListaCompra> aPasarADespensa = recargada.getLineas().stream().filter(LineaListaCompra::isComprada).toList();
        List<Long> idsComprados = aPasarADespensa.stream().map(l -> l.getIngrediente().getId()).toList();
        Map<Long, Despensa> despensaActual = idsComprados.isEmpty()
                ? Map.of()
                : despensaRepository.findByUsuarioIdAndIngredienteIdIn(usuarioId, idsComprados).stream()
                        .collect(Collectors.toMap(d -> d.getIngrediente().getId(), Function.identity()));

        for (LineaListaCompra linea : aPasarADespensa) {
            Despensa d = despensaActual.get(linea.getIngrediente().getId());
            if (d == null) {
                d = new Despensa();
                d.setUsuario(usuarioRepository.getReferenceById(usuarioId));
                d.setIngrediente(linea.getIngrediente());
                d.setCantidad(linea.getCantidad());
            } else {
                d.setCantidad(d.getCantidad().add(linea.getCantidad()));
                // Si lo que había ya estaba caducado, la compra nueva lo "renueva" (sin fecha conocida)
                if (d.getFechaCaducidad() != null && d.getFechaCaducidad().isBefore(hoy)) {
                    d.setFechaCaducidad(null);
                }
            }
            despensaRepository.save(d);
        }

        recargada.setEstado(EstadoLista.CERRADA);
        recargada.setCerradaEn(LocalDateTime.now(clock));
        log.info("Lista {} del usuario {} cerrada: {} líneas pasan a la despensa", listaId, usuarioId, aPasarADespensa.size());
        return listaMapper.toResponse(recargada);
    }

    @Override
    public ListaCompraResponse obtener(Long usuarioId, Long listaId) {
        return listaMapper.toResponse(cargarPropia(usuarioId, listaId));
    }

    // ------------------------------------------------------------------ auxiliares

    private ListaCompra cargarPropia(Long usuarioId, Long listaId) {
        ListaCompra lista = listaRepository.findConLineasById(listaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la lista de la compra con id " + listaId));
        // Regla de propiedad: solo la dueña de la lista puede verla o cerrarla
        if (!lista.getUsuario().getId().equals(usuarioId)) {
            throw new PermisoDenegadoException("Esta lista de la compra no es tuya");
        }
        return lista;
    }

    private ListaCompra nuevaLista(Long usuarioId) {
        ListaCompra lista = new ListaCompra();
        lista.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        lista.setEstado(EstadoLista.ABIERTA);
        lista.setCreadaEn(LocalDateTime.now(clock));
        return lista;
    }
}
