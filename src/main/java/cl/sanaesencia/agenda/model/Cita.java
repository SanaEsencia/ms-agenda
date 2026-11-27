package cl.sanaesencia.agenda.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Entidad que se guarda en la tabla "citas" de MySQL (igual a CitaEntity de la app)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "citas")
public class Cita {

    // Clave primaria autoincremental (la pone MySQL)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El correo del paciente es obligatorio")
    @Email(message = "El correo del paciente no es valido")
    @Column(nullable = false)
    private String correoPaciente;

    @NotBlank(message = "El nombre del paciente es obligatorio")
    @Column(nullable = false)
    private String nombrePaciente;

    @NotNull(message = "Debe elegir un servicio")
    private Long servicioId;

    @NotNull(message = "Debe elegir un profesional")
    private Long terapeutaId;

    // Mismo formato que la app: "dd/MM/yyyy"
    @NotBlank(message = "La fecha es obligatoria")
    @Pattern(regexp = "\\d{2}/\\d{2}/\\d{4}", message = "La fecha debe tener formato dd/MM/yyyy")
    @Column(nullable = false)
    private String fecha;

    // Mismo formato que la app: "HH:mm"
    @NotBlank(message = "La hora es obligatoria")
    @Pattern(regexp = "\\d{2}:\\d{2}", message = "La hora debe tener formato HH:mm")
    @Column(nullable = false)
    private String hora;

    // Se guarda como texto ("PRESENCIAL" u "ONLINE")
    @NotNull(message = "Debe elegir una modalidad")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Modalidad modalidad;

    // Box del 1 al 8, lo asigna el servidor. Vale 0 si la cita es online
    private Integer box;

    // Lo asigna el servidor: toda cita nueva parte como AGENDADA
    @Enumerated(EnumType.STRING)
    private EstadoCita estado;

    // Motivo de la consulta (opcional)
    private String motivo;
}