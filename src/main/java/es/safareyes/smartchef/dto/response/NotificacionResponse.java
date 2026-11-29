package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.TipoNotificacion;
import es.safareyes.smartchef.entity.TipoRecurso;

import java.time.LocalDateTime;

public record NotificacionResponse(
        Long id,
        TipoNotificacion tipo,
        String mensaje,
        TipoRecurso recurso,
        Long recursoId,
        boolean leida,
        LocalDateTime creadaEn
) {
}
