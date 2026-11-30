package cp.campus.hotelcampus.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "habitaciones")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Habitacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String numero;

    // Muchas habitaciones pertenecen a un tipo
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_id", nullable = false)
    private TipoHabitacion tipo;

    @Column(nullable = false)
    private int camas;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precio;

    public Habitacion(String numero, TipoHabitacion tipo, int camas, BigDecimal precio) {
        this.numero = numero;
        this.tipo = tipo;
        this.camas = camas;
        this.precio = precio;
    }
}
