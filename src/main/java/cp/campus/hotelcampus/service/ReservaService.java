package cp.campus.hotelcampus.service;

import cp.campus.hotelcampus.dto.DetalleReservaResponse;
import cp.campus.hotelcampus.dto.ReservaRequest;
import cp.campus.hotelcampus.dto.ReservaResponse;
import cp.campus.hotelcampus.entity.*;
import cp.campus.hotelcampus.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

// Como PedidoService en todolist
@Service
@Validated
@Transactional(readOnly = true)
public class ReservaService {

    private static final BigDecimal TASA_DESCUENTO_VIP = new BigDecimal("0.10");

    private final ReservaRepository reservaRepository;
    private final DetalleReservaRepository detalleRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final HabitacionRepository habitacionRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(ReservaRepository reservaRepository,
                          DetalleReservaRepository detalleRepository,
                          ClienteRepository clienteRepository,
                          EmpleadoRepository empleadoRepository,
                          HabitacionRepository habitacionRepository,
                          UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.detalleRepository = detalleRepository;
        this.clienteRepository = clienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.habitacionRepository = habitacionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public ReservaResponse crear(@NotNull @Valid ReservaRequest request) {
        Cliente cliente;
        if (esAdmin()) {
            if (request.clienteId() == null) {
                throw new IllegalArgumentException("El administrador debe indicar el cliente");
            }
            cliente = clienteRepository.findById(request.clienteId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el cliente con ID " + request.clienteId()));
        } else {
            cliente = clienteActual();
        }

        Empleado empleado = empleadoRepository.findById(request.empleadoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el empleado con ID " + request.empleadoId()));

        // El constructor valida las fechas
        Reserva reserva = new Reserva(cliente, empleado, request.fechaIngreso(), request.fechaSalida());

        var incluidas = new HashSet<Long>();
        for (Long habitacionId : request.habitacionIds()) {
            if (!incluidas.add(habitacionId)) {
                throw new IllegalArgumentException("La habitación está repetida: " + habitacionId);
            }
            Habitacion habitacion = habitacionRepository.findById(habitacionId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe la habitación con ID " + habitacionId));

            if (detalleRepository
                    .existsByHabitacion_IdAndReserva_FechaIngresoLessThanAndReserva_FechaSalidaGreaterThan(
                            habitacionId, request.fechaSalida(), request.fechaIngreso())) {
                throw new IllegalArgumentException(
                        "La habitación " + habitacion.getNumero() + " está ocupada en esas fechas");
            }
            reserva.agregarHabitacion(habitacion);
        }

        reserva.calcularTotales(cliente.isVip() ? TASA_DESCUENTO_VIP : BigDecimal.ZERO);

        return toResponse(reservaRepository.save(reserva));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<ReservaResponse> listar() {
        return reservaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public Optional<ReservaResponse> buscarPorId(Long id) {
        Optional<Reserva> reserva = reservaRepository.findById(id);
        if (!esAdmin()) {   // un cliente solo ve sus propias reservas
            Long miId = clienteActual().getId();
            reserva = reserva.filter(r -> r.getCliente().getId().equals(miId));
        }
        return reserva.map(this::toResponse);
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public List<ReservaResponse> listarMias() {
        return reservaRepository.findByCliente_CorreoIgnoreCase(usuarioActual().getEmail())
                .stream().map(this::toResponse).toList();
    }

    private ReservaResponse toResponse(Reserva r) {
        List<DetalleReservaResponse> detalles = r.getDetalles().stream()
                .map(d -> new DetalleReservaResponse(d.getHabitacion().getId(),
                        d.getHabitacion().getNumero(), d.getNoches(),
                        d.getPrecioNoche(), d.calcularImporte()))
                .toList();
        return new ReservaResponse(r.getId(), r.getCliente().getNombre(), r.getEmpleado().getNombre(),
                r.getFechaIngreso(), r.getFechaSalida(), r.getSubtotal(),
                r.getDescuento(), r.getTotal(), detalles);
    }

    private Cliente clienteActual() {
        return clienteRepository.findByCorreoIgnoreCase(usuarioActual().getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Tu usuario no tiene un cliente asociado"));
    }

    // El token guarda el id del usuario que inició sesión
    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BadCredentialsException("Autenticación requerida");
        }
        return usuarioRepository.findById(Long.valueOf(auth.getName()))
                .orElseThrow(() -> new BadCredentialsException("Usuario no disponible"));
    }

    private boolean esAdmin() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
