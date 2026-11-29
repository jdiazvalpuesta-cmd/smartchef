package es.safareyes.smartchef.security;

import es.safareyes.smartchef.entity.Rol;
import es.safareyes.smartchef.entity.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Usuario autenticado. Se obtiene en los controladores con @AuthenticationPrincipal. */
public class UsuarioPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String contrasena;
    private final Rol rol;

    public UsuarioPrincipal(Usuario usuario) {
        this.id = usuario.getId();
        this.email = usuario.getEmail();
        this.contrasena = usuario.getContrasena();
        this.rol = usuario.getRol();
    }

    public Long getId() {
        return id;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean esAdmin() {
        return rol == Rol.ADMIN;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return contrasena;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
