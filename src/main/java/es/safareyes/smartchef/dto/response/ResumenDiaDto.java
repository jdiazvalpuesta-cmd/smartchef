package es.safareyes.smartchef.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Proyección por record: se construye con SELECT new ... en JPQL (Q5). */
public record ResumenDiaDto(
        LocalDate fecha,
        BigDecimal calorias,
        Long comidas
) {
}
