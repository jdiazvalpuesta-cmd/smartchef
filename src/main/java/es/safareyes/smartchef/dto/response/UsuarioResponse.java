package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.Rol;
import es.safareyes.smartchef.entity.TipoPreferencia;

import java.util.Set;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        Rol rol,
        Set<TipoPreferencia> preferencias
) {
}
