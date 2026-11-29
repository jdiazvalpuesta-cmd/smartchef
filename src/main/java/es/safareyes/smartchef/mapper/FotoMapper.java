package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.FotoResponse;
import es.safareyes.smartchef.entity.FotoReceta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FotoMapper {

    @Mapping(target = "url", expression = "java(\"/api/v1/fotos/\" + foto.getId())")
    FotoResponse toResponse(FotoReceta foto);

    List<FotoResponse> toResponseList(List<FotoReceta> fotos);
}
