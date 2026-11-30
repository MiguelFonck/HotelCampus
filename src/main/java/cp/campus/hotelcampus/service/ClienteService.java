package cp.campus.hotelcampus.service;

import cp.campus.hotelcampus.dto.ClienteRequest;
import cp.campus.hotelcampus.dto.ClienteResponse;
import cp.campus.hotelcampus.entity.Cliente;
import cp.campus.hotelcampus.repository.ClienteRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public ClienteResponse crear(@NotNull @Valid ClienteRequest request) {
        String correo = request.correo().strip().toLowerCase();
        if (clienteRepository.existsByCorreoIgnoreCase(correo)) {
            throw new IllegalArgumentException("Ya existe un cliente con el correo " + correo);
        }
        Cliente cliente = new Cliente(request.nombre().strip(), request.numero().strip(), correo);
        return toResponse(clienteRepository.save(cliente));
    }

    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Optional<ClienteResponse> buscarPorId(Long id) {
        return clienteRepository.findById(id).map(this::toResponse);
    }

    @Transactional
    public ClienteResponse cambiarVip(Long id, boolean vip) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el cliente con ID " + id));
        cliente.cambiarVip(vip);   // al terminar la transacción se guarda solo
        return toResponse(cliente);
    }

    private ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNombre(), c.getNumero(), c.getCorreo(), c.isVip());
    }
}
