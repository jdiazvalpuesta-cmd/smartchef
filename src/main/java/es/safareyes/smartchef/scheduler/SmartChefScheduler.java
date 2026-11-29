package es.safareyes.smartchef.scheduler;

import es.safareyes.smartchef.service.CaducidadService;
import es.safareyes.smartchef.service.RegistroComidaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Las tareas NO contienen lógica: solo llaman a los servicios (que son idempotentes).
 * Las expresiones cron están en application.yml; el perfil "dev" las acorta para poder probarlas.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class SmartChefScheduler {

    private final CaducidadService caducidadService;
    private final RegistroComidaService registroComidaService;

    /** Cada día: avisa de lo que caduca en 2 días o menos y elimina lo caducado hace más de 7 días. */
    @Scheduled(cron = "${app.scheduling.caducidad-cron}", zone = "Europe/Madrid")
    public void tareaCaducidad() {
        log.info("[TAREA] Caducidad de la despensa: inicio");
        try {
            int avisos = caducidadService.avisarProximasCaducidades();
            int purgados = caducidadService.purgarCaducados();
            log.info("[TAREA] Caducidad de la despensa: fin ({} avisos nuevos, {} eliminados)", avisos, purgados);
        } catch (RuntimeException e) {
            log.error("[TAREA] Caducidad de la despensa: error", e);
        }
    }

    /** Cada lunes: resumen de la semana anterior para cada persona con comidas registradas. */
    @Scheduled(cron = "${app.scheduling.resumen-semanal-cron}", zone = "Europe/Madrid")
    public void tareaResumenSemanal() {
        log.info("[TAREA] Resumen semanal: inicio");
        try {
            int nuevos = registroComidaService.enviarResumenesSemanales();
            log.info("[TAREA] Resumen semanal: fin ({} notificaciones nuevas)", nuevos);
        } catch (RuntimeException e) {
            log.error("[TAREA] Resumen semanal: error", e);
        }
    }
}
