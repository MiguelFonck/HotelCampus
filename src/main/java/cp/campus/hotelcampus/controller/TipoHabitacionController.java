package cp.campus.hotelcampus.controller;

import cp.campus.hotelcampus.dto.*;
import cp.campus.hotelcampus.service.TipoHabitacionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipos")
@Tag(name = "Tipos de habitación")
public class TipoHabitacionController {

    private final TipoHabitacionService tipoHabitacionService;

    public TipoHabitacionController(TipoHabitacionService tipoHabitacionService) {
        this.tipoHabitacionService = tipoHabitacionService;
    }

    @PostMapping                     // POST = crear
    public ResponseEntity<TipoHabitacionResponse> crear(@Valid @RequestBody TipoHabitacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipoHabitacionService.crear(request));
    }

    @GetMapping                      // GET = consultar
    public ResponseEntity<List<TipoHabitacionResponse>> listar() {
        return ResponseEntity.ok(tipoHabitacionService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoHabitacionResponse> buscarPorId(@PathVariable("id") Long id) {
        return tipoHabitacionService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
