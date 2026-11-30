package cp.campus.hotelcampus.dto;

import jakarta.validation.constraints.*;

// Datos que entran para crear un cliente
public record ClienteRequest(
        @NotBlank @Size(max = 100)
        String nombre,

        @NotBlank @Size(max = 10)           // teléfono, máximo 10 caracteres
        String numero,

        @NotBlank @Email @Size(max = 100)   // @Email revisa el formato del correo
        String correo
) {
}
