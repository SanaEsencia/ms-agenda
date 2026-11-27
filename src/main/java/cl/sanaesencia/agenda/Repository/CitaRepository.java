package cl.sanaesencia.agenda.Repository;

import cl.sanaesencia.agenda.model.Cita;
import cl.sanaesencia.agenda.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Acceso a la tabla "citas". JpaRepository ya trae save, findAll, findById y deleteById
@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    // GET /api/citas?correo=... -> citas de un paciente
    List<Cita> findByCorreoPaciente(String correoPaciente);

    // GET /api/citas?terapeutaId=... -> citas de un profesional
    List<Cita> findByTerapeutaId(Long terapeutaId);

    // Citas que siguen activas en un dia (las canceladas no ocupan box ni hora)
    List<Cita> findByFechaAndEstadoNot(String fecha, EstadoCita estado);

    // true si el profesional ya tiene una cita activa a esa fecha y hora
    boolean existsByTerapeutaIdAndFechaAndHoraAndEstadoNot(Long terapeutaId, String fecha, String hora, EstadoCita estado);
}