package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.response.NotificacionResponse;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.entity.Notificacion;
import es.safareyes.smartchef.entity.TipoNotificacion;
import es.safareyes.smartchef.entity.TipoRecurso;
import es.safareyes.smartchef.exception.PermisoDenegadoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.mapper.NotificacionMapper;
import es.safareyes.smartchef.repository.NotificacionRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionMapper notificacionMapper;
    private final Clock clock;

    @Override
    @Transactional
    public void crear(Long usuarioId, TipoNotificacion tipo, String mensaje, TipoRecurso recurso, Long recursoId) {
        guardar(usuarioId, tipo, mensaje, recurso, recursoId, null);
    }

    @Override
    @Transactional
    public boolean crearUnaVez(Long usuarioId, TipoNotificacion tipo, String mensaje, TipoRecurso recurso,
                               Long recursoId, String clave) {
        if (notificacionRepository.existsByUsuarioIdAndClave(usuarioId, clave)) {
            return false;
        }
        guardar(usuarioId, tipo, mensaje, recurso, recursoId, clave);
        return true;
    }

    private void guardar(Long usuarioId, TipoNotificacion tipo, String mensaje, TipoRecurso recurso,
                         Long recursoId, String clave) {
        Notificacion n = new Notificacion();
        n.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        n.setTipo(tipo);
        n.setMensaje(mensaje.length() > 500 ? mensaje.substring(0, 500) : mensaje);
        n.setRecurso(recurso);
        n.setRecursoId(recursoId);
        n.setLeida(false);
        n.setCreadaEn(LocalDateTime.now(clock));
        n.setClave(clave);
        notificacionRepository.save(n);
        log.debug("Notificación {} creada para el usuario {}", tipo, usuarioId);
    }

    @Override
    public PageResponse<NotificacionResponse> listar(Long usuarioId, Boolean leida, Pageable pageable) {
        Page<Notificacion> pagina = (leida == null)
                ? notificacionRepository.findByUsuarioIdOrderByCreadaEnDesc(usuarioId, pageable)
                : notificacionRepository.findByUsuarioIdAndLeidaOrderByCreadaEnDesc(usuarioId, leida, pageable);
        return PageResponse.de(pagina.map(notificacionMapper::toResponse));
    }

    @Override
    @Transactional
    public NotificacionResponse marcarLeida(Long usuarioId, Long notificacionId) {
        Notificacion n = notificacionRepository.findById(notificacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la notificación con id " + notificacionId));
        // Regla de propiedad: cada persona solo toca las suyas
        if (!n.getUsuario().getId().equals(usuarioId)) {
            throw new PermisoDenegadoException("Esta notificación no es tuya");
        }
        n.setLeida(true);
        return notificacionMapper.toResponse(n);
    }
}
