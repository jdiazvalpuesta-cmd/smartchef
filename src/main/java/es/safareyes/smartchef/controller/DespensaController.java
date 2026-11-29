package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.request.DespensaUpsertRequest;
import es.safareyes.smartchef.dto.response.DespensaItemResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.DespensaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/despensa")
@RequiredArgsConstructor
@Tag(name = "Despensa", description = "Los ingredientes que tengo en casa (solo veo la mía)")
public class DespensaController {

    private final DespensaService despensaService;

    @GetMapping
    @Operation(summary = "Mi despensa, con los próximos a caducar primero")
    public List<DespensaItemResponse> listar(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return despensaService.listar(usuario.getId());
    }

    @PutMapping("/{ingredienteId}")
    @Operation(summary = "Añadir o actualizar cantidad y caducidad de un ingrediente",
            description = "Con cantidad 0 el ingrediente se elimina de la despensa (204).")
    public ResponseEntity<DespensaItemResponse> guardar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                                        @PathVariable Long ingredienteId,
                                                        @Valid @RequestBody DespensaUpsertRequest request) {
        return despensaService.guardar(usuario.getId(), ingredienteId, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
