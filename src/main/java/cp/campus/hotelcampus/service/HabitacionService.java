package cp.campus.hotelcampus.service;

import cp.campus.hotelcampus.dto.HabitacionRequest;
import cp.campus.hotelcampus.dto.HabitacionResponse;
import cp.campus.hotelcampus.entity.Habitacion;
import cp.campus.hotelcampus.entity.TipoHabitacion;
import cp.campus.hotelcampus.repository.HabitacionRepository;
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
public class HabitacionService {

    private final HabitacionRepository habitacionRepository;
    private final TipoHabitacionRepository tipoRepository;

    public HabitacionService(HabitacionRepository habitacionRepository,
                             TipoHabitacionRepository tipoRepository) {
        this.habitacionRepository = habitacionRepository;
        this.tipoRepository = tipoRepository;
    }

    @Transactional
    public HabitacionResponse crear(@NotNull @Valid HabitacionRequest request) {
        String numero = request.numero().strip();
        if (habitacionRepository.existsByNumero(numero)) {
            throw new IllegalArgumentException("Ya existe una habitación con el número " + numero);
        }
        TipoHabitacion tipo = tipoRepository.findById(request.tipoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el tipo con ID " + request.tipoId()));

        Habitacion habitacion = new Habitacion(numero, tipo, request.camas(), request.precio());
        return toResponse(habitacionRepository.save(habitacion));
    }

    public List<HabitacionResponse> listar() {
        return habitacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Optional<HabitacionResponse> buscarPorId(Long id) {
        return habitacionRepository.findById(id).map(this::toResponse);
    }

    public List<HabitacionResponse> listarPorTipo(Long tipoId) {
        return habitacionRepository.findByTipo_Id(tipoId).stream().map(this::toResponse).toList();
    }

    private HabitacionResponse toResponse(Habitacion h) {
        return new HabitacionResponse(h.getId(), h.getNumero(), h.getTipo().getId(),
                h.getTipo().getNombre(), h.getCamas(), h.getPrecio());
    }
}
