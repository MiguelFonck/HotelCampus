package cp.campus.hotelcampus.service;

import cp.campus.hotelcampus.dto.EmpleadoRequest;
import cp.campus.hotelcampus.dto.EmpleadoResponse;
import cp.campus.hotelcampus.entity.Empleado;
import cp.campus.hotelcampus.repository.EmpleadoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;

    public EmpleadoService(EmpleadoRepository empleadoRepository) {
        this.empleadoRepository = empleadoRepository;
    }

    @Transactional
    public EmpleadoResponse crear(@NotNull @Valid EmpleadoRequest request) {
        Empleado empleado = new Empleado(request.nombre().strip());
        return toResponse(empleadoRepository.save(empleado));
    }

    public List<EmpleadoResponse> listar() {
        return empleadoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<EmpleadoResponse> buscarPorId(@NotNull @Positive Long id) {
        return empleadoRepository.findById(id).map(this::toResponse);
    }

    private EmpleadoResponse toResponse(Empleado empleado) {
        return new EmpleadoResponse(empleado.getId(), empleado.getNombre());
    }
}
