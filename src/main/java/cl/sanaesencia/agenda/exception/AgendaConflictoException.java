package cl.sanaesencia.agenda.exception;

// Se lanza cuando la hora ya esta tomada: profesional ocupado o sin boxes (responde 409)
public class AgendaConflictoException extends RuntimeException {
    public AgendaConflictoException(String mensaje) {
        super(mensaje);
    }
}