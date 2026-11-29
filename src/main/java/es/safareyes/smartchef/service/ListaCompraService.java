package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.CerrarListaCompraRequest;
import es.safareyes.smartchef.dto.request.ListaCompraDesdeRecetaRequest;
import es.safareyes.smartchef.dto.response.ListaCompraResponse;

public interface ListaCompraService {

    /** RN-05: escala, resta la despensa y suma a la lista abierta (la crea si no existe). */
    ListaCompraResponse anadirDesdeReceta(Long usuarioId, ListaCompraDesdeRecetaRequest request);

    /** RN-06: cierra la lista y pasa lo comprado a la despensa. */
    ListaCompraResponse cerrar(Long usuarioId, Long listaId, CerrarListaCompraRequest request);

    ListaCompraResponse obtener(Long usuarioId, Long listaId);
}
