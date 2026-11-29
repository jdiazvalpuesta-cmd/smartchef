package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.EstadoLista;
import es.safareyes.smartchef.entity.ListaCompra;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ListaCompraRepository extends JpaRepository<ListaCompra, Long> {

    // Q1 + Q8: lista abierta de una persona con sus líneas
    @EntityGraph(attributePaths = {"lineas", "lineas.ingrediente"})
    Optional<ListaCompra> findByUsuarioIdAndEstado(Long usuarioId, EstadoLista estado);

    @EntityGraph(attributePaths = {"lineas", "lineas.ingrediente"})
    Optional<ListaCompra> findConLineasById(Long id);
}
