package cl.sanaesencia.agenda.exception;

// Se lanza cuando la cita no cumple una regla de la agenda (responde 400)
public class DatosInvalidosException extends RuntimeException {
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}