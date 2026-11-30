package cp.campus.hotelcampus.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReservaResponse(
        Long id,
        String nombreCliente,
        String nombreEmpleado,
        LocalDate fechaIngreso,
        LocalDate fechaSalida,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total,
        List<DetalleReservaResponse> detalles
) {
}
