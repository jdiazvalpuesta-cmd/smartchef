package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.NotificacionResponse;
import es.safareyes.smartchef.entity.Notificacion;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificacionMapper {

    NotificacionResponse toResponse(Notificacion notificacion);
}
