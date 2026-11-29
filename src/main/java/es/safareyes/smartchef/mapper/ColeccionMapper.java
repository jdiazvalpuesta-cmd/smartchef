package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.ColeccionResponse;
import es.safareyes.smartchef.dto.response.RecetaEnColeccionResponse;
import es.safareyes.smartchef.entity.Coleccion;
import es.safareyes.smartchef.entity.ColeccionReceta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ColeccionMapper {

    ColeccionResponse toResponse(Coleccion coleccion);

    List<ColeccionResponse> toResponseList(List<Coleccion> colecciones);

    // RN-09: una receta retirada se sigue viendo en la colección, marcada como retirada
    @Mapping(target = "recetaId", source = "receta.id")
    @Mapping(target = "titulo", source = "receta.titulo")
    @Mapping(target = "fotoPortadaId", source = "receta.fotoPortadaId")
    @Mapping(target = "retirada", expression = "java(!coleccionReceta.getReceta().isActiva())")
    RecetaEnColeccionResponse toRecetaResponse(ColeccionReceta coleccionReceta);
}
