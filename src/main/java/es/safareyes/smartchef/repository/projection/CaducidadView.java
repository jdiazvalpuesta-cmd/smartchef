package es.safareyes.smartchef.repository.projection;

import java.time.LocalDate;

/** Proyección por interfaz (Q5): solo las columnas necesarias para los avisos de caducidad. */
public interface CaducidadView {
    Long getDespensaId();
    Long getUsuarioId();
    Long getIngredienteId();
    String getIngredienteNombre();
    LocalDate getFechaCaducidad();
}
