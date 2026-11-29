package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.FotoReceta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FotoRecetaRepository extends JpaRepository<FotoReceta, Long> {

    // Q1
    long countByRecetaId(Long recetaId);

    // Q1
    List<FotoReceta> findByRecetaIdOrderByOrdenAsc(Long recetaId);

    // Q1 (findFirst + OrderBy): siguiente foto a promocionar como portada
    Optional<FotoReceta> findFirstByRecetaIdAndPortadaFalseOrderByOrdenAsc(Long recetaId);

    Optional<FotoReceta> findByRecetaIdAndPortadaTrue(Long recetaId);

    @Query("SELECT COALESCE(MAX(f.orden), 0) FROM FotoReceta f WHERE f.receta.id = :recetaId")
    Integer maxOrden(@Param("recetaId") Long recetaId);
}
