package cp.campus.hotelcampus.service;

import cp.campus.hotelcampus.dto.TipoHabitacionRequest;
import cp.campus.hotelcampus.dto.TipoHabitacionResponse;
import cp.campus.hotelcampus.entity.TipoHabitacion;
import cp.campus.hotelcampus.repository.TipoHabitacionRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class TipoHabitacionService {

    private final TipoHabitacionRepository tipoRepository;

    public TipoHabitacionService(TipoHabitacionRepository tipoRepository) {
        this.tipoRepository = tipoRepository;
    }

    @Transactional
    public TipoHabitacionResponse crear(@NotNull @Valid TipoHabitacionRequest request) {
        String nombre = request.nombre().strip();
        if (tipoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe el tipo " + nombre);
        }
        return toResponse(tipoRepository.save(new TipoHabitacion(nombre)));
    }

    public List<TipoHabitacionResponse> listar() {
        return tipoRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Optional<TipoHabitacionResponse> buscarPorId(Long id) {
        return tipoRepository.findById(id).map(this::toResponse);
    }

    private TipoHabitacionResponse toResponse(TipoHabitacion tipo) {
        return new TipoHabitacionResponse(tipo.getId(), tipo.getNombre());
    }
}
