package cp.campus.hotelcampus.repository;

import cp.campus.hotelcampus.entity.TipoHabitacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoHabitacionRepository extends JpaRepository<TipoHabitacion, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}
