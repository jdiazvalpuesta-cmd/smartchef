package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Q1
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // Q1
    boolean existsByEmailIgnoreCase(String email);

    // Q8: carga el usuario con sus preferencias en una sola consulta
    @EntityGraph(attributePaths = "preferencias")
    Optional<Usuario> findConPreferenciasById(Long id);
}
