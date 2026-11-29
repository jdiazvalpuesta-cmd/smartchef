package es.safareyes.smartchef.service;

import java.math.BigDecimal;

/** Constantes de las reglas de negocio de SmartChef. */
public final class ReglasNegocio {

    private ReglasNegocio() {
    }

    /** RN-02: una receta es rápida si tarda 30 minutos o menos. */
    public static final int MINUTOS_MAX_RAPIDA = 30;

    /** RN-02: una receta es económica si cuesta 2,50 € o menos por ración. */
    public static final BigDecimal COSTE_MAX_ECONOMICA = new BigDecimal("2.50");

    /** RN: como máximo 5 fotos por receta (1 portada + 4 adicionales). */
    public static final int MAX_FOTOS_RECETA = 5;

    /** Tarea programada: se avisa de lo que caduca en 2 días o menos. */
    public static final int DIAS_AVISO_CADUCIDAD = 2;

    /** Tarea programada: se eliminan de la despensa los caducados hace más de 7 días. */
    public static final int DIAS_PURGA_CADUCADOS = 7;

    public static final String NOMBRE_FAVORITAS = "Favoritas";
}
