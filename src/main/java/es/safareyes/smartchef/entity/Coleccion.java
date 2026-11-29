package es.safareyes.smartchef.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"usuario", "recetas"})
@Entity
@Table(name = "colecciones")
public class Coleccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 100)
    private String nombre;

    /** La colección «Favoritas» se crea al registrarse y no se puede borrar (RN-08). */
    @Column(nullable = false)
    private boolean favoritas;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @OneToMany(mappedBy = "coleccion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("agregadaEn ASC, id ASC")
    private Set<ColeccionReceta> recetas = new LinkedHashSet<>();
}
