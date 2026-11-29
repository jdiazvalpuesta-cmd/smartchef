package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.RegistroComidaCreateRequest;
import es.safareyes.smartchef.dto.response.RegistroComidaResponse;
import es.safareyes.smartchef.dto.response.SemanaResponse;

import java.time.LocalDate;

public interface RegistroComidaService {

    RegistroComidaResponse registrar(Long usuarioId, RegistroComidaCreateRequest request);

    RegistroComidaResponse obtener(Long usuarioId, Long registroId);

    /** Semana (lunes a domingo) que contiene la fecha, con calorías por día. */
    SemanaResponse semana(Long usuarioId, LocalDate fecha);

    /** Tarea programada de los lunes: resumen de la semana anterior. Idempotente. */
    int enviarResumenesSemanales();
}
