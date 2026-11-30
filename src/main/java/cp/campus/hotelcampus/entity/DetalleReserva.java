package cp.campus.hotelcampus.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// Como DetallePedido en todolist
@Entity
@Table(name = "detalles_reserva")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class DetalleReserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reserva_id", nullable = false)
    private Reserva reserva;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "habitacion_id", nullable = false)
    private Habitacion habitacion;

    @Column(nullable = false)
    private int noches;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precioNoche;

    DetalleReserva(Reserva reserva, Habitacion habitacion, int noches) {
        if (reserva == null || habitacion == null) {
            throw new IllegalArgumentException("La reserva y la habitación son obligatorias");
        }
        if (noches <= 0) {
            throw new IllegalArgumentException("Las noches deben ser mayores a cero");
        }
        this.reserva = reserva;
        this.habitacion = habitacion;
        this.noches = noches;
        this.precioNoche = habitacion.getPrecio();   // se guarda el precio del momento
    }

    public BigDecimal calcularImporte() {
        return precioNoche.multiply(BigDecimal.valueOf(noches));
    }
}
