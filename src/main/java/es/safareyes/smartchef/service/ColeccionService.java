package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.response.ColeccionResponse;

import java.util.List;

public interface ColeccionService {

    List<ColeccionResponse> listar(Long usuarioId);

    /** Guarda la receta en la colección (la crea si no existe). Idempotente (RN-08). */
    ColeccionResponse guardarReceta(Long usuarioId, String nombre, Long recetaId);

    ColeccionResponse quitarReceta(Long usuarioId, String nombre, Long recetaId);

    /** La colección «Favoritas» no se puede borrar. */
    void borrar(Long usuarioId, String nombre);

    void crearFavoritas(Long usuarioId);
}
