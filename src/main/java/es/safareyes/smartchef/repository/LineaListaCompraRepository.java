package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.LineaListaCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface LineaListaCompraRepository extends JpaRepository<LineaListaCompra, Long> {

    // Q4: marca como compradas las líneas indicadas
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE LineaListaCompra l SET l.comprada = true WHERE l.lista.id = :listaId AND l.id IN :ids")
    int marcarCompradas(@Param("listaId") Long listaId, @Param("ids") Collection<Long> ids);
}
