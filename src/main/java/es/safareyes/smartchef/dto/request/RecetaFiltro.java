package es.safareyes.smartchef.dto.request;

import es.safareyes.smartchef.entity.Dificultad;

/**
 * Filtros opcionales y combinables del catálogo (query params).
 * Si no se indica ninguno de vegetariana / sinGluten / rapida / economica y hay sesión iniciada,
 * se aplican las preferencias guardadas en el perfil (RN-03).
 */
public record RecetaFiltro(
        String texto,
        Dificultad dificultad,
        Integer tiempoMax,
        Integer caloriasMax,
        Long ingredienteId,
        Boolean vegetariana,
        Boolean sinGluten,
        Boolean rapida,
        Boolean economica,
        Boolean ignorarPreferencias
) {
}
