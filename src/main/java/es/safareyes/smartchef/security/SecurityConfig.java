package es.safareyes.smartchef.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Autorización en dos niveles:
 *  1) por ruta, aquí, en el SecurityFilterChain;
 *  2) por método, con @PreAuthorize (EnableMethodSecurity) en los controladores.
 * Las reglas de PROPIEDAD del recurso (mi despensa, mis notificaciones, mi receta...) se aplican en los servicios.
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final RestAuthenticationEntryPoint entryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)   // API sin estado: no hay sesión ni cookies
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        // Públicos: Swagger, autenticación, descarga de fotos y catálogo
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/fotos/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/recetas", "/api/v1/recetas/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/ingredientes", "/api/v1/ingredientes/*").permitAll()

                        // Catálogo de ingredientes y recetas: CHEF (y ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/v1/ingredientes").hasAnyRole("CHEF", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ingredientes/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/recetas").hasAnyRole("CHEF", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/recetas/*").hasAnyRole("CHEF", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/recetas/*").hasAnyRole("CHEF", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/recetas/*/fotos").hasAnyRole("CHEF", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/fotos/*").hasAnyRole("CHEF", "ADMIN")

                        // Informes: ADMIN y CHEF
                        .requestMatchers("/api/v1/informes/**").hasAnyRole("ADMIN", "CHEF")

                        // Funciones personales: USUARIO
                        .requestMatchers(HttpMethod.POST, "/api/v1/recetas/buscar-por-ingredientes").hasRole("USUARIO")
                        .requestMatchers("/api/v1/despensa/**", "/api/v1/listas-compra/**",
                                "/api/v1/colecciones/**", "/api/v1/registros/**",
                                "/api/v1/usuarios/me/preferencias").hasRole("USUARIO")

                        // Notificaciones y perfil: cualquier persona autenticada (solo ve las suyas)
                        .requestMatchers("/api/v1/notificaciones/**", "/api/v1/usuarios/me").authenticated()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, userDetailsService),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }
}
