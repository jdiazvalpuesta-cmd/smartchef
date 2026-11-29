package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.request.RegistroComidaCreateRequest;
import es.safareyes.smartchef.dto.response.RegistroComidaResponse;
import es.safareyes.smartchef.dto.response.SemanaResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.RegistroComidaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/registros")
@RequiredArgsConstructor
@Tag(name = "Historial", description = "Lo que he cocinado cada día y la semana con sus calorías")
public class RegistroComidaController {

    private final RegistroComidaService registroService;

    @PostMapping
    @Operation(summary = "Registrar lo cocinado (desayuno, comida o cena)",
            description = "Un registro por día y momento (409 si está duplicado). No se admiten fechas futuras. "
                    + "Con descontarDespensa=true se restan de la despensa las cantidades usadas, sin bajar de cero.")
    public ResponseEntity<RegistroComidaResponse> registrar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                                            @Valid @RequestBody RegistroComidaCreateRequest request) {
        RegistroComidaResponse creado = registroService.registrar(usuario.getId(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @GetMapping("/semana")
    @Operation(summary = "Mi semana por días con las calorías totales",
            description = "Semana de lunes a domingo que contiene la fecha indicada (por defecto, hoy).")
    public SemanaResponse semana(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return registroService.semana(usuario.getId(), fecha);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver uno de mis registros")
    public RegistroComidaResponse obtener(@AuthenticationPrincipal UsuarioPrincipal usuario, @PathVariable Long id) {
        return registroService.obtener(usuario.getId(), id);
    }
}
