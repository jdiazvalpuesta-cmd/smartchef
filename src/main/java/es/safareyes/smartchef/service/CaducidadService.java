package es.safareyes.smartchef.service;

/** Lógica de las tareas programadas de la despensa (el scheduler solo las invoca). */
public interface CaducidadService {

    /** Avisa de lo que caduca en 2 días o menos. Idempotente. Devuelve cuántos avisos nuevos creó. */
    int avisarProximasCaducidades();

    /** Elimina de la despensa lo caducado hace más de 7 días. Devuelve cuántas filas borró. */
    int purgarCaducados();
}
