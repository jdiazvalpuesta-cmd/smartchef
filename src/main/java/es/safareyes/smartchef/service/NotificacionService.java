package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.response.NotificacionResponse;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.entity.TipoNotificacion;
import es.safareyes.smartchef.entity.TipoRecurso;
import org.springframework.data.domain.Pageable;

public interface NotificacionService {

    void crear(Long usuarioId, TipoNotificacion tipo, String mensaje, TipoRecurso recurso, Long recursoId);

    /** Crea la notificación solo si no existe ya otra con la misma clave para esa persona. */
    boolean crearUnaVez(Long usuarioId, TipoNotificacion tipo, String mensaje, TipoRecurso recurso, Long recursoId, String clave);

    PageResponse<NotificacionResponse> listar(Long usuarioId, Boolean leida, Pageable pageable);

    NotificacionResponse marcarLeida(Long usuarioId, Long notificacionId);
}
