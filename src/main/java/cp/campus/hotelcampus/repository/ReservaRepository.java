package cp.campus.hotelcampus.repository;

import cp.campus.hotelcampus.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByCliente_CorreoIgnoreCase(String correo);
}
