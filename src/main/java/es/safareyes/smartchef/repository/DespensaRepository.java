package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.Despensa;
import es.safareyes.smartchef.repository.projection.CaducidadView;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DespensaRepository extends JpaRepository<Despensa, Long> {

    // Q1 + Q8: la despensa con los próximos a caducar primero (los sin fecha, al final)
    @EntityGraph(attributePaths = "ingrediente")
    List<Despensa> findByUsuarioIdOrderByFechaCaducidadAsc(Long usuarioId);

    // Q1
    Optional<Despensa> findByUsuarioIdAndIngredienteId(Long usuarioId, Long ingredienteId);

    // Q1
    List<Despensa> findByUsuarioIdAndIngredienteIdIn(Long usuarioId, Collection<Long> ingredienteIds);

    // Q1 (LessThan + countBy): cuántos ingredientes caducados tiene una persona
    long countByUsuarioIdAndFechaCaducidadLessThan(Long usuarioId, LocalDate fecha);

    // Q2: ids de ingredientes disponibles (los caducados no cuentan, RN-04)
    @Query("""
            SELECT d.ingrediente.id FROM Despensa d
            WHERE d.usuario.id = :usuarioId
              AND (d.fechaCaducidad IS NULL OR d.fechaCaducidad >= :hoy)
            """)
    List<Long> findIdsIngredientesDisponibles(@Param("usuarioId") Long usuarioId, @Param("hoy") LocalDate hoy);

    // Q5 (proyección por interfaz): ingredientes que caducan en un rango de fechas
    @Query("""
            SELECT d.id AS despensaId, d.usuario.id AS usuarioId, d.ingrediente.id AS ingredienteId,
                   d.ingrediente.nombre AS ingredienteNombre, d.fechaCaducidad AS fechaCaducidad
            FROM Despensa d
            WHERE d.fechaCaducidad BETWEEN :desde AND :hasta
            ORDER BY d.usuario.id, d.fechaCaducidad
            """)
    List<CaducidadView> findCaducidades(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    // Q4: borrado masivo (tarea programada): caducados hace más de 7 días
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Despensa d WHERE d.fechaCaducidad < :limite")
    int eliminarCaducadosAntesDe(@Param("limite") LocalDate limite);
}
