package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.UnidadMedida;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespensaItemResponse(
        Long ingredienteId,
        String nombre,
        UnidadMedida unidad,
        BigDecimal cantidad,
        LocalDate fechaCaducidad,
        boolean caducado,
        Long diasParaCaducar
) {
}
