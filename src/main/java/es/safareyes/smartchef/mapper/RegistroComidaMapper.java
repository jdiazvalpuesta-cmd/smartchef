package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.RegistroComidaResponse;
import es.safareyes.smartchef.entity.RegistroComida;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RegistroComidaMapper {

    @Mapping(target = "recetaId", source = "receta.id")
    @Mapping(target = "recetaTitulo", source = "receta.titulo")
    @Mapping(target = "recetaRetirada", expression = "java(registro.getReceta() != null && !registro.getReceta().isActiva())")
    RegistroComidaResponse toResponse(RegistroComida registro);

    List<RegistroComidaResponse> toResponseList(List<RegistroComida> registros);
}
