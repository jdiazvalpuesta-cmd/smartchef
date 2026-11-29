package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.request.RegistroRequest;
import es.safareyes.smartchef.dto.response.UsuarioResponse;
import es.safareyes.smartchef.entity.Preferencia;
import es.safareyes.smartchef.entity.TipoPreferencia;
import es.safareyes.smartchef.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponse toResponse(Usuario usuario);

    // La contraseña se cifra en el servicio: nunca se copia en claro; el rol lo fija el servicio
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contrasena", ignore = true)
    @Mapping(target = "rol", ignore = true)
    @Mapping(target = "preferencias", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    Usuario toEntity(RegistroRequest request);

    default TipoPreferencia preferenciaACodigo(Preferencia preferencia) {
        return preferencia == null ? null : preferencia.getCodigo();
    }
}
