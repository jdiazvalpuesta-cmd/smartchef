package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.PreferenciasRequest;
import es.safareyes.smartchef.dto.response.UsuarioResponse;
import es.safareyes.smartchef.entity.TipoPreferencia;

import java.util.Set;

public interface UsuarioService {

    UsuarioResponse obtenerPerfil(Long usuarioId);

    UsuarioResponse actualizarPreferencias(Long usuarioId, PreferenciasRequest request);

    /** Preferencias guardadas en el perfil (RN-03). */
    Set<TipoPreferencia> preferenciasDe(Long usuarioId);
}
