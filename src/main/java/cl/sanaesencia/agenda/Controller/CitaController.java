package cl.sanaesencia.agenda.Controller;

import cl.sanaesencia.agenda.Service.CitaService;
import cl.sanaesencia.agenda.dto.CambioEstadoRequest;
import cl.sanaesencia.agenda.model.Cita;
import cl.sanaesencia.agenda.model.Modalidad;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Rutas de la agenda que consume la app (puerto 8082)
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    // GET /api/citas                  -> todas (administracion)
    // GET /api/citas?correo=...       -> citas de un paciente
    // GET /api/citas?terapeutaId=...  -> citas de un profesional
    @GetMapping
    public ResponseEntity<List<Cita>> listar(
            @RequestParam(required = false) String correo,
            @RequestParam(required = false) Long terapeutaId) {
        if (correo != null) {
            return ResponseEntity.ok(citaService.listarPorCorreo(correo));
        }
        if (terapeutaId != null) {
            return ResponseEntity.ok(citaService.listarPorTerapeuta(terapeutaId));
        }
        return ResponseEntity.ok(citaService.listarTodas());
    }

    // GET /api/citas/ocupadas?fecha=30/11/2026&terapeutaId=2&modalidad=PRESENCIAL -> ["10:00", ...]
    @GetMapping("/ocupadas")
    public ResponseEntity<List<String>> ocupadas(
            @RequestParam String fecha,
            @RequestParam Long terapeutaId,
            @RequestParam Modalidad modalidad) {
        return ResponseEntity.ok(citaService.horasOcupadas(fecha, terapeutaId, modalidad));
    }

    // POST /api/citas -> 201 con la cita creada (el servidor asigna box y estado)
    @PostMapping
    public ResponseEntity<Cita> agendar(@Valid @RequestBody Cita cita) {
        Cita creada = citaService.agendar(cita);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // PUT /api/citas/{id}/estado  body { "estado": "CANCELADA" }
    @PutMapping("/{id}/estado")
    public ResponseEntity<Cita> cambiarEstado(
            @PathVariable Long id,
            @RequestBody CambioEstadoRequest request) {
        return ResponseEntity.ok(citaService.cambiarEstado(id, request.getEstado()));
    }

    // DELETE /api/citas/{id} -> 204 sin contenido
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        citaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}