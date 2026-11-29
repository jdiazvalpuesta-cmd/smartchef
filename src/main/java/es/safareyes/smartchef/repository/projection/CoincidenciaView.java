package es.safareyes.smartchef.repository.projection;

/** Proyección por interfaz sobre una consulta SQL nativa (Q3 + Q5). */
public interface CoincidenciaView {
    Long getRecetaId();
    Long getTotalIngredientes();
    Long getDisponibles();
}
