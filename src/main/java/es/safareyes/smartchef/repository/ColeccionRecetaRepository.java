package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.dto.response.RecetaPopularResponse;
import es.safareyes.smartchef.entity.ColeccionReceta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ColeccionRecetaRepository extends JpaRepository<ColeccionReceta, Long> {

    // Q1
    boolean existsByColeccionIdAndRecetaId(Long coleccionId, Long recetaId);

    Optional<ColeccionReceta> findByColeccionIdAndRecetaId(Long coleccionId, Long recetaId);

    // Q2 (JOIN): personas que tienen una receta en alguna colección (aviso de receta retirada)
    @Query("""
            SELECT DISTINCT c.usuario.id FROM ColeccionReceta cr
            JOIN cr.coleccion c
            WHERE cr.receta.id = :recetaId
            """)
    List<Long> findUsuarioIdsConRecetaGuardada(@Param("recetaId") Long recetaId);

    // Q2 (JOIN + COUNT + GROUP BY) + Q5 (SELECT new con record): recetas más guardadas
    @Query("""
            SELECT new es.safareyes.smartchef.dto.response.RecetaPopularResponse(r.id, r.titulo, COUNT(cr))
            FROM ColeccionReceta cr JOIN cr.receta r
            WHERE cr.agregadaEn >= :desde AND cr.agregadaEn < :hasta
            GROUP BY r.id, r.titulo
            ORDER BY COUNT(cr) DESC, r.titulo ASC
            """)
    List<RecetaPopularResponse> findMasGuardadas(@Param("desde") LocalDateTime desde,
                                                 @Param("hasta") LocalDateTime hasta,
                                                 Pageable pageable);
}
