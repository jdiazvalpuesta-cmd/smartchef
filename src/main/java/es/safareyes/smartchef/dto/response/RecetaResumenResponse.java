package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.Dificultad;

import java.math.BigDecimal;

public record RecetaResumenResponse(
        Long id,
        String titulo,
        Integer tiempoPreparacion,
        Integer raciones,
        Dificultad dificultad,
        BigDecimal caloriasPorRacion,
        BigDecimal costePorRacion,
        boolean vegetariana,
        boolean sinGluten,
        boolean rapida,
        boolean economica,
        String autorNombre,
        Long fotoPortadaId
) {
}
