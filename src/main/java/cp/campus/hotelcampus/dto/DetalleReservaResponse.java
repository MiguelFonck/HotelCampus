package cp.campus.hotelcampus.dto;

import java.math.BigDecimal;

public record DetalleReservaResponse(
        Long habitacionId, String numeroHabitacion, int noches, BigDecimal precioNoche, BigDecimal importe
) {
}
