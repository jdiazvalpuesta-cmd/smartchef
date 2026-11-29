package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.repository.projection.CoincidenciaView;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** JpaSpecificationExecutor habilita los filtros dinámicos del catálogo (Q7). */
public interface RecetaRepository extends JpaRepository<Receta, Long>, JpaSpecificationExecutor<Receta> {

    // Q8: receta con autor, ingredientes (Set) y pasos (List) en UNA consulta
    @EntityGraph(attributePaths = {"autor", "ingredientes", "ingredientes.ingrediente", "pasos"})
    @Query("SELECT r FROM Receta r WHERE r.id = :id")
    Optional<Receta> findDetalleById(@Param("id") Long id);

    // Q8: varias recetas con sus ingredientes (búsqueda por ingredientes)
    @EntityGraph(attributePaths = {"autor", "ingredientes", "ingredientes.ingrediente"})
    List<Receta> findConIngredientesByIdIn(Collection<Long> ids);

    // Q1
    boolean existsByIdAndAutorId(Long id, Long autorId);

    // Q2 (JOIN): todas las recetas que usan un ingrediente (para recalcular coste y calorías)
    @EntityGraph(attributePaths = {"ingredientes", "ingredientes.ingrediente"})
    @Query("SELECT DISTINCT r FROM Receta r JOIN r.ingredientes ri WHERE ri.ingrediente.id = :ingredienteId")
    List<Receta> findConIngrediente(@Param("ingredienteId") Long ingredienteId);

    // Q2 (JOIN): recetas activas que usan un ingrediente (sugerencia en el aviso de caducidad)
    @Query("""
            SELECT DISTINCT r FROM Receta r JOIN r.ingredientes ri
            WHERE ri.ingrediente.id = :ingredienteId AND r.activa = true
            ORDER BY r.id
            """)
    List<Receta> findActivasConIngrediente(@Param("ingredienteId") Long ingredienteId, Pageable pageable);

    // Q3 (SQL nativo, PostgreSQL: FILTER, GROUP BY + HAVING) + Q5 (proyección por interfaz)
    // Solo recetas con MÁS del 50 % de sus ingredientes disponibles, ordenadas por porcentaje (RN-04)
    @Query(value = """
            SELECT ri.receta_id AS "recetaId",
                   COUNT(*)     AS "totalIngredientes",
                   COUNT(*) FILTER (WHERE ri.ingrediente_id IN (:ids)) AS "disponibles"
            FROM recetas_ingredientes ri
            JOIN recetas r ON r.id = ri.receta_id
            WHERE r.activa = TRUE
            GROUP BY ri.receta_id
            HAVING COUNT(*) FILTER (WHERE ri.ingrediente_id IN (:ids)) * 2 > COUNT(*)
            ORDER BY COUNT(*) FILTER (WHERE ri.ingrediente_id IN (:ids)) * 1.0 / COUNT(*) DESC, ri.receta_id
            """, nativeQuery = true)
    List<CoincidenciaView> buscarCoincidencias(@Param("ids") Collection<Long> ids);
}
