package cl.sanaesencia.agenda.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;
import java.util.NoSuchElementException;

// Convierte las excepciones en el formato acordado con el equipo: { "mensaje": "..." }
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 400: reglas de la agenda (domingo, fecha pasada, hora fuera de horario)
    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(DatosInvalidosException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // 400: fallo alguna validacion de la entidad (@NotBlank, @Pattern...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return respuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    // 400: JSON mal escrito o un enum que no existe (ej. "modalidad": "HOLA")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalido(HttpMessageNotReadableException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "El formato de los datos enviados no es valido");
    }

    // 400: falta un parametro o viene con un tipo incorrecto en la URL
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> parametroInvalido(Exception ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "Faltan parametros o tienen un valor no valido");
    }

    // 404: la cita no existe
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NoSuchElementException ex) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // 409: profesional ocupado o sin boxes libres
    @ExceptionHandler(AgendaConflictoException.class)
    public ResponseEntity<Map<String, String>> conflicto(AgendaConflictoException ex) {
        return respuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    // 500: cualquier otro error que no esperabamos
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> general(Exception ex) {
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private ResponseEntity<Map<String, String>> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("mensaje", mensaje));
    }
}