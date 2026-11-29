package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.response.InformePopularesResponse;

import java.time.LocalDate;

public interface InformeService {

    InformePopularesResponse recetasPopulares(LocalDate desde, LocalDate hasta);
}
