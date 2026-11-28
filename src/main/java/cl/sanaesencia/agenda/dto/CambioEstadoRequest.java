package cl.sanaesencia.agenda.dto;

import cl.sanaesencia.agenda.model.EstadoCita;
import lombok.Data;

// Body del PUT /api/citas/{id}/estado -> { "estado": "CANCELADA" }
@Data
public class CambioEstadoRequest {
    private EstadoCita estado;
}