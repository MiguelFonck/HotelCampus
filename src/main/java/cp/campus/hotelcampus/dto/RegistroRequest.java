package cp.campus.hotelcampus.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 10) String numero,
        @NotBlank @Size(max = 100) @Email String email,
        @NotBlank @Size(min = 12, max = 72) String password
) {
}
