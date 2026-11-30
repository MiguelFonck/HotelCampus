package cp.campus.hotelcampus.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Como Categoria en todolist
@Entity
@Table(name = "tipos_habitacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class TipoHabitacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String nombre;

    public TipoHabitacion(String nombre) {
        this.nombre = nombre;
    }
}
