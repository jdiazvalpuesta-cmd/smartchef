package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.Ingrediente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    // Q1 + Q6: búsqueda por texto, paginada (endpoint 6)
    Page<Ingrediente> findByNombreContainingIgnoreCase(String texto, Pageable pageable);

    boolean existsByNombreIgnoreCase(String nombre);
}
