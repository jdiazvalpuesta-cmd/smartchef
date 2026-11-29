package es.safareyes.smartchef.dto.response;

public record AuthResponse(
        String token,
        String tipo,
        long expiraEnMinutos,
        UsuarioResponse usuario
) {
}
