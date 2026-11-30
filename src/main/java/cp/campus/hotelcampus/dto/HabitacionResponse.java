package cp.campus.hotelcampus.dto;

import java.math.BigDecimal;

public record HabitacionResponse(
        Long id, String numero, Long tipoId, String tipo, int camas, BigDecimal precio
) {
}
