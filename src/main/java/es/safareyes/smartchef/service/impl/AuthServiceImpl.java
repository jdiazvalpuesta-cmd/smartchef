package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.LoginRequest;
import es.safareyes.smartchef.dto.request.RegistroRequest;
import es.safareyes.smartchef.dto.response.AuthResponse;
import es.safareyes.smartchef.entity.Rol;
import es.safareyes.smartchef.entity.Usuario;
import es.safareyes.smartchef.exception.ConflictoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.mapper.UsuarioMapper;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.security.JwtService;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.AuthService;
import es.safareyes.smartchef.service.ColeccionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ColeccionService coleccionService;

    @Override
    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe un usuario con el email " + email);
        }
        Usuario usuario = usuarioMapper.toEntity(request);
        usuario.setEmail(email);
        usuario.setContrasena(passwordEncoder.encode(request.contrasena()));   // BCrypt
        usuario.setRol(Rol.USUARIO);                                            // rol básico
        usuario = usuarioRepository.save(usuario);

        coleccionService.crearFavoritas(usuario.getId());                       // RN-08
        log.info("Nuevo usuario registrado: {} (id {})", email, usuario.getId());
        return respuesta(new UsuarioPrincipal(usuario), usuario);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim(), request.contrasena()));
        UsuarioPrincipal principal = (UsuarioPrincipal) autenticacion.getPrincipal();
        Usuario usuario = usuarioRepository.findConPreferenciasById(principal.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario"));
        log.info("Login correcto: {}", principal.getUsername());
        return respuesta(principal, usuario);
    }

    private AuthResponse respuesta(UsuarioPrincipal principal, Usuario usuario) {
        return new AuthResponse(jwtService.generarToken(principal), "Bearer",
                jwtService.getExpiracionMinutos(), usuarioMapper.toResponse(usuario));
    }
}
