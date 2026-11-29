package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.Dificultad;

import java.math.BigDecimal;
import java.util.List;

public record RecetaDetalleResponse(
        Long id,
        String titulo,
        String descripcion,
        Integer tiempoPreparacion,
        Integer raciones,
        Dificultad dificultad,
        BigDecimal caloriasPorRacion,
        BigDecimal costePorRacion,
        boolean vegetariana,
        boolean sinGluten,
        boolean rapida,
        boolean economica,
        boolean activa,
        String autorNombre,
        List<RecetaIngredienteResponse> ingredientes,
        List<PasoResponse> pasos,
        List<FotoResponse> fotos
) {
}
