package es.safareyes.smartchef.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Receta. Los campos caloriasPorRacion, costePorRacion, vegetariana y sinGluten son CALCULADOS
 * por el servicio a partir de los ingredientes (RN-02); nunca se aceptan desde el cliente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"autor", "ingredientes", "pasos", "fotos"})
@Entity
@Table(name = "recetas")
public class Receta extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(name = "tiempo_preparacion", nullable = false)
    private Integer tiempoPreparacion;

    @Column(nullable = false)
    private Integer raciones;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Dificultad dificultad;

    @Column(name = "calorias_por_racion", nullable = false, precision = 10, scale = 2)
    private BigDecimal caloriasPorRacion = BigDecimal.ZERO;

    @Column(name = "coste_por_racion", nullable = false, precision = 10, scale = 2)
    private BigDecimal costePorRacion = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean vegetariana;

    @Column(name = "sin_gluten", nullable = false)
    private boolean sinGluten;

    /** Baja lógica (RN-09). */
    @Column(nullable = false)
    private boolean activa = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    /** Set (y no List) para poder cargarlo junto a los pasos sin MultipleBagFetchException. */
    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private Set<RecetaIngrediente> ingredientes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<Paso> pasos = new ArrayList<>();

    @OneToMany(mappedBy = "receta")
    @OrderBy("orden ASC")
    private List<FotoReceta> fotos = new ArrayList<>();

    /** Id de la foto de portada, calculado en la propia SELECT (sin consultas extra). */
    @Formula("(SELECT f.id FROM fotos_recetas f WHERE f.receta_id = id AND f.portada = TRUE)")
    private Long fotoPortadaId;
}
