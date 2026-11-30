package cp.campus.hotelcampus.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Como Pedido en todolist
@Entity
@Table(name = "reservas")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private LocalDate fechaIngreso;

    @Column(nullable = false)
    private LocalDate fechaSalida;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal descuento;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    // Una reserva tiene varios detalles (una habitación por detalle)
    @OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleReserva> detalles = new ArrayList<>();

    public Reserva(Cliente cliente, Empleado empleado, LocalDate fechaIngreso, LocalDate fechaSalida) {
        if (cliente == null || empleado == null) {
            throw new IllegalArgumentException("El cliente y el empleado son obligatorios");
        }
        if (fechaIngreso == null || fechaSalida == null || !fechaSalida.isAfter(fechaIngreso)) {
            throw new IllegalArgumentException("La fecha de salida debe ser posterior a la de ingreso");
        }
        this.cliente = cliente;
        this.empleado = empleado;
        this.fechaIngreso = fechaIngreso;
        this.fechaSalida = fechaSalida;
        this.subtotal = new BigDecimal("0.00");
        this.descuento = new BigDecimal("0.00");
        this.total = new BigDecimal("0.00");
    }

    public List<DetalleReserva> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public void agregarHabitacion(Habitacion habitacion) {
        int noches = (int) ChronoUnit.DAYS.between(fechaIngreso, fechaSalida);
        detalles.add(new DetalleReserva(this, habitacion, noches));
    }

    public void calcularTotales(BigDecimal tasaDescuento) {
        if (detalles.isEmpty()) {
            throw new IllegalStateException("La reserva debe tener al menos una habitación");
        }
        subtotal = detalles.stream()
                .map(DetalleReserva::calcularImporte)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
        descuento = subtotal.multiply(tasaDescuento).setScale(2, RoundingMode.HALF_UP);
        total = subtotal.subtract(descuento);
    }
}
