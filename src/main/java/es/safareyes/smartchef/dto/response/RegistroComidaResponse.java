package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.MomentoComida;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistroComidaResponse(
        Long id,
        LocalDate fecha,
        MomentoComida momento,
        Long recetaId,
        String recetaTitulo,
        boolean recetaRetirada,
        String descripcionLibre,
        Integer raciones,
        BigDecimal calorias
) {
}
