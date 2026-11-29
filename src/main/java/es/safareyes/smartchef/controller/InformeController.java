package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.response.InformePopularesResponse;
import es.safareyes.smartchef.service.InformeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
@Tag(name = "Informes", description = "Estadísticas para el equipo de SmartChef")
public class InformeController {

    private final InformeService informeService;

    @GetMapping("/recetas-populares")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF')")
    @Operation(summary = "Recetas más cocinadas y más guardadas (ADMIN, CHEF)",
            description = "Rango de fechas opcional (por defecto, los últimos 30 días). Top 10 de cada lista.")
    public InformePopularesResponse recetasPopulares(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return informeService.recetasPopulares(desde, hasta);
    }
}
