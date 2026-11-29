package es.safareyes.smartchef.service;

import es.safareyes.smartchef.entity.Dificultad;
import es.safareyes.smartchef.entity.FotoReceta;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Q7: filtros opcionales y combinables para el catálogo de recetas (JpaSpecificationExecutor). */
public final class RecetaSpecifications {

    private RecetaSpecifications() {
    }

    /** Solo recetas activas (RN-09) y con foto de portada (aparecen en el catálogo). */
    public static Specification<Receta> visibleEnCatalogo() {
        return (root, query, cb) -> {
            // Evita N+1 con el autor, salvo en la consulta de conteo de la paginación
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("autor", JoinType.LEFT);
            }
            Subquery<Long> portada = query.subquery(Long.class);
            Root<FotoReceta> foto = portada.from(FotoReceta.class);
            portada.select(foto.get("id"))
                    .where(cb.equal(foto.get("receta"), root), cb.isTrue(foto.get("portada")));
            return cb.and(cb.isTrue(root.get("activa")), cb.exists(portada));
        };
    }

    public static Specification<Receta> tituloContiene(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String patron = "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("titulo")), patron);
    }

    public static Specification<Receta> conDificultad(Dificultad dificultad) {
        return dificultad == null ? null : (root, query, cb) -> cb.equal(root.get("dificultad"), dificultad);
    }

    public static Specification<Receta> tiempoMaximo(Integer minutos) {
        return minutos == null ? null : (root, query, cb) -> cb.lessThanOrEqualTo(root.<Integer>get("tiempoPreparacion"), minutos);
    }

    public static Specification<Receta> caloriasMaximas(Integer calorias) {
        return calorias == null ? null
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.<java.math.BigDecimal>get("caloriasPorRacion"),
                java.math.BigDecimal.valueOf(calorias));
    }

    public static Specification<Receta> vegetariana(Boolean activo) {
        return Boolean.TRUE.equals(activo) ? (root, query, cb) -> cb.isTrue(root.get("vegetariana")) : null;
    }

    public static Specification<Receta> sinGluten(Boolean activo) {
        return Boolean.TRUE.equals(activo) ? (root, query, cb) -> cb.isTrue(root.get("sinGluten")) : null;
    }

    /** RN-02: rápida = 30 minutos o menos. */
    public static Specification<Receta> rapida(Boolean activo) {
        return Boolean.TRUE.equals(activo)
                ? (root, query, cb) -> cb.lessThanOrEqualTo(root.<Integer>get("tiempoPreparacion"), ReglasNegocio.MINUTOS_MAX_RAPIDA)
                : null;
    }

    /** RN-02: económica = 2,50 € o menos por ración. */
    public static Specification<Receta> economica(Boolean activo) {
        return Boolean.TRUE.equals(activo)
                ? (root, query, cb) -> cb.lessThanOrEqualTo(root.<java.math.BigDecimal>get("costePorRacion"),
                ReglasNegocio.COSTE_MAX_ECONOMICA)
                : null;
    }

    public static Specification<Receta> usaIngrediente(Long ingredienteId) {
        if (ingredienteId == null) {
            return null;
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<RecetaIngrediente> linea = sub.from(RecetaIngrediente.class);
            sub.select(linea.get("id"))
                    .where(cb.equal(linea.get("receta"), root),
                            cb.equal(linea.get("ingrediente").get("id"), ingredienteId));
            return cb.exists(sub);
        };
    }

    /** Combina todos los filtros presentes con AND. */
    public static Specification<Receta> combinar(List<Specification<Receta>> filtros) {
        List<Specification<Receta>> presentes = new ArrayList<>();
        for (Specification<Receta> f : filtros) {
            if (f != null) {
                presentes.add(f);
            }
        }
        return Specification.allOf(presentes);
    }
}
