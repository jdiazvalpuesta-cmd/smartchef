package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.dto.response.RecetaPopularResponse;
import es.safareyes.smartchef.dto.response.ResumenDiaDto;
import es.safareyes.smartchef.entity.MomentoComida;
import es.safareyes.smartchef.entity.RegistroComida;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface RegistroComidaRepository extends JpaRepository<RegistroComida, Long> {

    // Q1 (existsBy, RN-07): un registro por día y momento
    boolean existsByUsuarioIdAndFechaAndMomento(Long usuarioId, LocalDate fecha, MomentoComida momento);

    // Q1 (Between + OrderBy) + Q8
    @EntityGraph(attributePaths = "receta")
    List<RegistroComida> findByUsuarioIdAndFechaBetweenOrderByFechaAsc(Long usuarioId, LocalDate desde, LocalDate hasta);

    // Q5 (SELECT new con record) + Q2 (agregado SUM/COUNT + GROUP BY): resumen de calorías por día
    @Query("""
            SELECT new es.safareyes.smartchef.dto.response.ResumenDiaDto(r.fecha, SUM(r.calorias), COUNT(r))
            FROM RegistroComida r
            WHERE r.usuario.id = :usuarioId AND r.fecha BETWEEN :desde AND :hasta
            GROUP BY r.fecha
            ORDER BY r.fecha
            """)
    List<ResumenDiaDto> resumenPorDia(@Param("usuarioId") Long usuarioId,
                                      @Param("desde") LocalDate desde,
                                      @Param("hasta") LocalDate hasta);

    // Q2 (JOIN + COUNT + GROUP BY) + Q5: recetas más cocinadas
    @Query("""
            SELECT new es.safareyes.smartchef.dto.response.RecetaPopularResponse(r.id, r.titulo, COUNT(rc))
            FROM RegistroComida rc JOIN rc.receta r
            WHERE rc.fecha BETWEEN :desde AND :hasta
            GROUP BY r.id, r.titulo
            ORDER BY COUNT(rc) DESC, r.titulo ASC
            """)
    List<RecetaPopularResponse> findMasCocinadas(@Param("desde") LocalDate desde,
                                                 @Param("hasta") LocalDate hasta,
                                                 Pageable pageable);

    // Q3 (SQL nativo: DATE_TRUNC, COALESCE): calorías de la semana (lunes a domingo) que contiene "referencia"
    @Query(value = """
            SELECT COALESCE(SUM(calorias), 0)
            FROM registros_comida
            WHERE usuario_id = :usuarioId
              AND fecha >= CAST(DATE_TRUNC('week', CAST(:referencia AS date)) AS date)
              AND fecha <  CAST(DATE_TRUNC('week', CAST(:referencia AS date)) + INTERVAL '7 days' AS date)
            """, nativeQuery = true)
    BigDecimal caloriasDeLaSemana(@Param("usuarioId") Long usuarioId, @Param("referencia") LocalDate referencia);

    // Q3 (SQL nativo): personas con comidas registradas en la semana que contiene "referencia"
    @Query(value = """
            SELECT DISTINCT usuario_id
            FROM registros_comida
            WHERE fecha >= CAST(DATE_TRUNC('week', CAST(:referencia AS date)) AS date)
              AND fecha <  CAST(DATE_TRUNC('week', CAST(:referencia AS date)) + INTERVAL '7 days' AS date)
            ORDER BY usuario_id
            """, nativeQuery = true)
    List<Long> findUsuariosConRegistrosEnSemana(@Param("referencia") LocalDate referencia);

    // cuenta de comidas de la semana (para el texto del resumen semanal)
    long countByUsuarioIdAndFechaBetween(Long usuarioId, LocalDate desde, LocalDate hasta);
}
