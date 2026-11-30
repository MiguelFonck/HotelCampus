package cp.campus.hotelcampus.dto;

import jakarta.validation.constraints.*;

public record EmpleadoRequest(
        @NotBlank @Size(max = 100)
        String nombre
) {
}
