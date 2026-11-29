package es.safareyes.smartchef.security;

import es.safareyes.smartchef.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMinutos;

    public JwtService(JwtProperties propiedades) {
        if (propiedades.secret() == null || propiedades.secret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("La variable JWT_SECRET debe tener al menos 32 caracteres (openssl rand -hex 32)");
        }
        this.clave = Keys.hmacShaKeyFor(propiedades.secret().getBytes(StandardCharsets.UTF_8));
        this.expiracionMinutos = propiedades.expirationMinutes();
    }

    public String generarToken(UsuarioPrincipal usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("uid", usuario.getId())
                .claim("rol", usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(expiracionMinutos, ChronoUnit.MINUTES)))
                .signWith(clave)
                .compact();
    }

    /** Valida firma y caducidad y devuelve el email. Lanza JwtException si el token no es válido. */
    public String extraerEmail(String token) {
        Claims claims = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        return claims.getSubject();
    }

    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }
}
