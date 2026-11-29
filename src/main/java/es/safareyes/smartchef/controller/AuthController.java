package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.request.LoginRequest;
import es.safareyes.smartchef.dto.request.RegistroRequest;
import es.safareyes.smartchef.dto.response.AuthResponse;
import es.safareyes.smartchef.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro y login (públicos)")
@SecurityRequirements
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    @Operation(summary = "Registro de una persona con el rol USUARIO",
            description = "Crea la cuenta, la colección «Favoritas» y devuelve ya el token JWT.")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest request) {
        AuthResponse respuesta = authService.registrar(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/v1/usuarios/me").build().toUri())
                .body(respuesta);
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Devuelve el token JWT (caduca a los 60 minutos).")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
