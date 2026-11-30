package cp.campus.hotelcampus.repository;

import cp.campus.hotelcampus.entity.Habitacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {
    @Override
    @EntityGraph(attributePaths = "tipo")
    List<Habitacion> findAll();

    @Override
    @EntityGraph(attributePaths = "tipo")
    Optional<Habitacion> findById(Long id);

    @EntityGraph(attributePaths = "tipo")
    List<Habitacion> findByTipo_Id(Long tipoId);

    boolean existsByNumero(String numero);
}
