package cp.campus.hotelcampus.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

// clienteId solo lo usa el ADMIN; un CLIENTE siempre reserva a su nombre
public record ReservaRequest(
        Long clienteId,
        @NotNull @Positive Long empleadoId,
        @NotNull LocalDate fechaIngreso,
        @NotNull LocalDate fechaSalida,
        @NotEmpty @Size(max = 20) List<@NotNull @Positive Long> habitacionIds
) {
}
