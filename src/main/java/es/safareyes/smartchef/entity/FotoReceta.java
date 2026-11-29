package es.safareyes.smartchef.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Metadatos de una foto. El fichero vive en disco con el nombre {@code claveDisco} (UUID). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "receta")
@Entity
@Table(name = "fotos_recetas")
public class FotoReceta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    @Column(name = "nombre_original", nullable = false, length = 255)
    private String nombreOriginal;

    @Column(name = "clave_disco", nullable = false, unique = true, length = 100)
    private String claveDisco;

    @Column(name = "tipo_contenido", nullable = false, length = 30)
    private String tipoContenido;

    @Column(nullable = false)
    private Long tamano;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false)
    private boolean portada;

    @Column(name = "subida_en", nullable = false)
    private LocalDateTime subidaEn;
}
