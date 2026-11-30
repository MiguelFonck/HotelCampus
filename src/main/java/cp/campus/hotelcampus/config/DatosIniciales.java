package cp.campus.hotelcampus.config;

import cp.campus.hotelcampus.dto.EmpleadoRequest;
import cp.campus.hotelcampus.dto.HabitacionRequest;
import cp.campus.hotelcampus.dto.TipoHabitacionRequest;
import cp.campus.hotelcampus.service.EmpleadoService;
import cp.campus.hotelcampus.service.HabitacionService;
import cp.campus.hotelcampus.service.TipoHabitacionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

// Datos de ejemplo: solo se crean si la base está vacía
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargar(TipoHabitacionService tipoService,
                             HabitacionService habitacionService,
                             EmpleadoService empleadoService) {
        return args -> {
            if (tipoService.listar().isEmpty()) {
                Long familiar = tipoService.crear(new TipoHabitacionRequest("Familiar")).id();
                Long suite = tipoService.crear(new TipoHabitacionRequest("Suite")).id();
                habitacionService.crear(new HabitacionRequest("205", familiar, 4, new BigDecimal("200000")));
                habitacionService.crear(new HabitacionRequest("301", suite, 2, new BigDecimal("350000")));
            }
            if (empleadoService.listar().isEmpty()) {
                empleadoService.crear(new EmpleadoRequest("Carlos Ruiz"));
            }
        };
    }
}
