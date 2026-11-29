package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.request.IngredienteRequest;
import es.safareyes.smartchef.dto.request.IngredienteUpdateRequest;
import es.safareyes.smartchef.dto.response.IngredienteResponse;
import es.safareyes.smartchef.entity.Ingrediente;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IngredienteMapper {

    IngredienteResponse toResponse(Ingrediente ingrediente);

    List<IngredienteResponse> toResponseList(List<Ingrediente> ingredientes);

    @Mapping(target = "id", ignore = true)
    Ingrediente toEntity(IngredienteRequest request);

    // Actualización parcial: los campos a null no pisan los valores actuales
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void actualizar(IngredienteUpdateRequest request, @MappingTarget Ingrediente ingrediente);
}
