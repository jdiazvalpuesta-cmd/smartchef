package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.DespensaItemResponse;
import es.safareyes.smartchef.entity.Despensa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DespensaMapper {

    @Mapping(target = "ingredienteId", source = "ingrediente.id")
    @Mapping(target = "nombre", source = "ingrediente.nombre")
    @Mapping(target = "unidad", source = "ingrediente.unidad")
    @Mapping(target = "caducado",
            expression = "java(despensa.getFechaCaducidad() != null && despensa.getFechaCaducidad().isBefore(java.time.LocalDate.now()))")
    @Mapping(target = "diasParaCaducar",
            expression = "java(despensa.getFechaCaducidad() == null ? null : java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), despensa.getFechaCaducidad()))")
    DespensaItemResponse toResponse(Despensa despensa);

    List<DespensaItemResponse> toResponseList(List<Despensa> despensas);
}
