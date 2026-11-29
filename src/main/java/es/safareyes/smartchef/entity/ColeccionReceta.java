package es.safareyes.smartchef.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Tabla intermedia N:M entre colecciones y recetas. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"coleccion", "receta"})
@Entity
@Table(name = "colecciones_recetas")
public class ColeccionReceta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coleccion_id", nullable = false)
    private Coleccion coleccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    @Column(name = "agregada_en", nullable = false)
    private LocalDateTime agregadaEn;
}
