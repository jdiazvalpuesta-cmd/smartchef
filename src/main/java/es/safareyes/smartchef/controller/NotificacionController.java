package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.response.NotificacionResponse;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
@Tag(name = "Notificaciones", description = "Mis avisos (solo veo los míos)")
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping
    @Operation(summary = "Mis notificaciones, paginadas, con filtro opcional ?leida=true|false")
    public PageResponse<NotificacionResponse> listar(
            @AuthenticationPrincipal UsuarioPrincipal usuario,
            @RequestParam(required = false) Boolean leida,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return notificacionService.listar(usuario.getId(), leida, pageable);
    }

    @PatchMapping("/{id}/leida")
    @Operation(summary = "Marcar una notificación como leída (403 si no es mía)")
    public NotificacionResponse marcarLeida(@AuthenticationPrincipal UsuarioPrincipal usuario, @PathVariable Long id) {
        return notificacionService.marcarLeida(usuario.getId(), id);
    }
}
