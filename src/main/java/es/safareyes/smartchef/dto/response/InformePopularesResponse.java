package es.safareyes.smartchef.dto.response;

import java.time.LocalDate;
import java.util.List;

public record InformePopularesResponse(
        LocalDate desde,
        LocalDate hasta,
        List<RecetaPopularResponse> masCocinadas,
        List<RecetaPopularResponse> masGuardadas
) {
}
