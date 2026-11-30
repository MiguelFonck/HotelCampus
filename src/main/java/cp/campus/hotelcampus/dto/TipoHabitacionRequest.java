package cp.campus.hotelcampus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoHabitacionRequest(@NotBlank @Size(max = 100) String nombre) {
}
