package cp.campus.hotelcampus.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record HabitacionRequest(
        @NotBlank @Size(max = 100) String numero,
        @NotNull @Positive Long tipoId,
        @Min(1) int camas,
        @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal precio
) {
}
