package es.safareyes.smartchef.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DiaSemanaResponse(
        LocalDate fecha,
        String diaSemana,
        BigDecimal calorias,
        List<RegistroComidaResponse> registros
) {
}
