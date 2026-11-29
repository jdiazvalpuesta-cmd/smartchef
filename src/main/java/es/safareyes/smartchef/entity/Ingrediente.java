package es.safareyes.smartchef.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "ingredientes")
public class Ingrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private UnidadMedida unidad;

    @Column(name = "calorias_por_unidad", nullable = false, precision = 10, scale = 4)
    private BigDecimal caloriasPorUnidad;

    @Column(name = "precio_por_unidad", nullable = false, precision = 10, scale = 4)
    private BigDecimal precioPorUnidad;

    @Column(nullable = false)
    private boolean vegetariano;

    @Column(name = "sin_gluten", nullable = false)
    private boolean sinGluten;
}
