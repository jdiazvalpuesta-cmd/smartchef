package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.Coleccion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ColeccionRepository extends JpaRepository<Coleccion, Long> {

    // Q1 + Q8: mis colecciones con sus recetas (Favoritas primero)
    @EntityGraph(attributePaths = {"recetas", "recetas.receta"})
    List<Coleccion> findByUsuarioIdOrderByFavoritasDescNombreAsc(Long usuarioId);

    // Q1
    Optional<Coleccion> findByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);
}
