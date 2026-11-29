package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.request.PreferenciasRequest;
import es.safareyes.smartchef.dto.response.UsuarioResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios/me")
@RequiredArgsConstructor
@Tag(name = "Perfil", description = "Mi perfil y mis preferencias de búsqueda")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Mi perfil, con mis preferencias guardadas")
    public UsuarioResponse perfil(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return usuarioService.obtenerPerfil(usuario.getId());
    }

    @PutMapping("/preferencias")
    @Operation(summary = "Guardar mis preferencias (VEGETARIANA, SIN_GLUTEN, RAPIDA, ECONOMICA)",
            description = "Se aplican por defecto en las búsquedas salvo que la petición indique otras (RN-03).")
    public UsuarioResponse preferencias(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                        @Valid @RequestBody PreferenciasRequest request) {
        return usuarioService.actualizarPreferencias(usuario.getId(), request);
    }
}
