package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.IngredienteRequest;
import es.safareyes.smartchef.dto.request.IngredienteUpdateRequest;
import es.safareyes.smartchef.dto.response.IngredienteResponse;
import es.safareyes.smartchef.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface IngredienteService {

    PageResponse<IngredienteResponse> buscar(String texto, Pageable pageable);

    IngredienteResponse obtener(Long id);

    IngredienteResponse crear(IngredienteRequest request);

    /** Al cambiar calorías, precio o aptitudes se recalculan las recetas que lo usan. */
    IngredienteResponse actualizar(Long id, IngredienteUpdateRequest request);
}
