package cp.campus.hotelcampus.repository;

import cp.campus.hotelcampus.entity.DetalleReserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DetalleReservaRepository extends JpaRepository<DetalleReserva, Long> {
    // ¿La habitación ya está ocupada en esas fechas?
    boolean existsByHabitacion_IdAndReserva_FechaIngresoLessThanAndReserva_FechaSalidaGreaterThan(
            Long habitacionId, LocalDate fechaSalida, LocalDate fechaIngreso);
}
