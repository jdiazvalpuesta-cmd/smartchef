package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.BusquedaPorIngredientesRequest;
import es.safareyes.smartchef.dto.response.RecetaSugeridaResponse;

import java.util.List;

public interface SugerenciaService {

    /** RN-04: recetas con más del 50 % de sus ingredientes disponibles, ordenadas por porcentaje. */
    List<RecetaSugeridaResponse> buscarPorIngredientes(Long usuarioId, BusquedaPorIngredientesRequest request);
}
