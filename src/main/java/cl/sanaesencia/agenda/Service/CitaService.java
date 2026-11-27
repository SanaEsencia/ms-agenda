package cl.sanaesencia.agenda.Service;

import cl.sanaesencia.agenda.Repository.CitaRepository;
import cl.sanaesencia.agenda.exception.AgendaConflictoException;
import cl.sanaesencia.agenda.exception.DatosInvalidosException;
import cl.sanaesencia.agenda.model.Cita;
import cl.sanaesencia.agenda.model.EstadoCita;
import cl.sanaesencia.agenda.model.Modalidad;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

// Reglas de negocio de la agenda (las mismas de Fechas.kt y GestorBoxes.kt de la app)
@Service
public class CitaService {

    // Horas en punto de atencion: 10 bloques al dia
    public static final List<String> HORAS = List.of(
            "09:00", "10:00", "11:00", "12:00", "13:00",
            "14:00", "15:00", "16:00", "17:00", "18:00");
    public static final int CANTIDAD_BOXES = 8;
    public static final int DIAS_MAXIMOS = 60;

    // STRICT rechaza fechas que no existen, como 31/02/2026
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final CitaRepository citaRepository;

    // Spring entrega el repositorio por el constructor (inyeccion de dependencias)
    public CitaService(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    // ---------- Consultas ----------

    public List<Cita> listarTodas() {
        return citaRepository.findAll();
    }

    public List<Cita> listarPorCorreo(String correo) {
        return citaRepository.findByCorreoPaciente(correo);
    }

    public List<Cita> listarPorTerapeuta(Long terapeutaId) {
        return citaRepository.findByTerapeutaId(terapeutaId);
    }

    public Cita buscarPorId(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe la cita con id " + id));
    }

    // Horas que la app debe mostrar como no disponibles para ese dia, profesional y modalidad
    public List<String> horasOcupadas(String fecha, Long terapeutaId, Modalidad modalidad) {
        List<Cita> activas = citaRepository.findByFechaAndEstadoNot(fecha, EstadoCita.CANCELADA);
        List<String> ocupadas = new ArrayList<>();
        for (String hora : HORAS) {
            boolean sinBox = modalidad == Modalidad.PRESENCIAL && boxLibre(activas, hora) == null;
            if (profesionalOcupado(activas, terapeutaId, hora) || sinBox) {
                ocupadas.add(hora);
            }
        }
        return ocupadas;
    }

    // ---------- Agendar ----------

    public Cita agendar(Cita cita) {
        LocalDate dia = validarFecha(cita.getFecha());

        if (!HORAS.contains(cita.getHora())) {
            throw new DatosInvalidosException("La hora debe ser en punto entre 09:00 y 18:00");
        }
        // Si es hoy, solo se puede desde la hora siguiente
        int hora = Integer.parseInt(cita.getHora().substring(0, 2));
        if (dia.equals(LocalDate.now()) && hora <= LocalTime.now().getHour()) {
            throw new DatosInvalidosException("Esa hora ya paso, elige una mas tarde");
        }

        // Un profesional no puede tener dos citas a la misma hora
        boolean ocupado = citaRepository.existsByTerapeutaIdAndFechaAndHoraAndEstadoNot(
                cita.getTerapeutaId(), cita.getFecha(), cita.getHora(), EstadoCita.CANCELADA);
        if (ocupado) {
            throw new AgendaConflictoException("El profesional ya tiene una cita a esa hora");
        }

        // Presencial: el servidor asigna el primer box libre. Online: box 0
        if (cita.getModalidad() == Modalidad.PRESENCIAL) {
            List<Cita> activas = citaRepository.findByFechaAndEstadoNot(cita.getFecha(), EstadoCita.CANCELADA);
            Integer box = boxLibre(activas, cita.getHora());
            if (box == null) {
                throw new AgendaConflictoException("No quedan boxes libres a esa hora");
            }
            cita.setBox(box);
        } else {
            cita.setBox(0);
        }

        // Datos que decide el servidor, no la app
        cita.setId(null);
        cita.setEstado(EstadoCita.AGENDADA);
        if (cita.getMotivo() == null) {
            cita.setMotivo("");
        }
        return citaRepository.save(cita);
    }

    // ---------- Cambiar estado y eliminar ----------

    // Al cancelar, la hora y el box quedan libres solos (las consultas ignoran las CANCELADA)
    public Cita cambiarEstado(Long id, EstadoCita nuevoEstado) {
        if (nuevoEstado == null) {
            throw new DatosInvalidosException("Debe indicar el estado");
        }
        Cita cita = buscarPorId(id);
        cita.setEstado(nuevoEstado);
        return citaRepository.save(cita);
    }

    public void eliminar(Long id) {
        if (!citaRepository.existsById(id)) {
            throw new NoSuchElementException("No existe la cita con id " + id);
        }
        citaRepository.deleteById(id);
    }

    // ---------- Reglas privadas ----------

    // Lunes a sabado, desde hoy hasta 60 dias adelante
    private LocalDate validarFecha(String fecha) {
        LocalDate dia;
        try {
            dia = LocalDate.parse(fecha, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new DatosInvalidosException("La fecha no existe: " + fecha);
        }
        LocalDate hoy = LocalDate.now();
        if (dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new DatosInvalidosException("El centro no atiende los domingos");
        }
        if (dia.isBefore(hoy)) {
            throw new DatosInvalidosException("No se puede agendar en una fecha pasada");
        }
        if (dia.isAfter(hoy.plusDays(DIAS_MAXIMOS))) {
            throw new DatosInvalidosException("Solo se puede agendar hasta " + DIAS_MAXIMOS + " dias hacia adelante");
        }
        return dia;
    }

    private boolean profesionalOcupado(List<Cita> activas, Long terapeutaId, String hora) {
        for (Cita c : activas) {
            if (c.getTerapeutaId().equals(terapeutaId) && c.getHora().equals(hora)) {
                return true;
            }
        }
        return false;
    }

    // Primer box libre (1 a 8) a esa hora, o null si estan todos ocupados
    private Integer boxLibre(List<Cita> activas, String hora) {
        for (int box = 1; box <= CANTIDAD_BOXES; box++) {
            boolean ocupado = false;
            for (Cita c : activas) {
                if (c.getHora().equals(hora) && c.getBox() != null && c.getBox() == box) {
                    ocupado = true;
                }
            }
            if (!ocupado) {
                return box;
            }
        }
        return null;
    }
}