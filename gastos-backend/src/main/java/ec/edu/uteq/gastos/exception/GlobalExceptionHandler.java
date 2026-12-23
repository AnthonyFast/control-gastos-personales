package ec.edu.uteq.gastos.exception;

import ec.edu.uteq.gastos.dto.response.ErrorResponse;
import ec.edu.uteq.gastos.dto.response.ErrorResponse.CampoError;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** ER-02: convierte toda excepción en la respuesta JSON de la sección 5.6 de la arquitectura. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String DATOS_INVALIDOS = "Datos inválidos";
    private static final String REVISAR_CAMPOS = "Revise los campos marcados";

    private final ErrorResponseFactory errorResponseFactory;

    public GlobalExceptionHandler(ErrorResponseFactory errorResponseFactory) {
        this.errorResponseFactory = errorResponseFactory;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException excepcion) {
        // Un solo mensaje por campo, aunque incumpla varias reglas
        Map<String, String> mensajes = new LinkedHashMap<>();
        for (FieldError error : excepcion.getBindingResult().getFieldErrors()) {
            mensajes.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        List<CampoError> campos = mensajes.entrySet().stream()
                .map(entrada -> new CampoError(entrada.getKey(), entrada.getValue()))
                .toList();
        return responder(HttpStatus.BAD_REQUEST, DATOS_INVALIDOS, REVISAR_CAMPOS, campos);
    }

    @ExceptionHandler(DatoInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarDatoInvalido(DatoInvalidoException excepcion) {
        List<CampoError> campos = List.of(new CampoError(excepcion.getCampo(), excepcion.getMessage()));
        return responder(HttpStatus.BAD_REQUEST, DATOS_INVALIDOS, REVISAR_CAMPOS, campos);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> manejarFormatoIncorrecto(Exception excepcion) {
        return responder(HttpStatus.BAD_REQUEST, DATOS_INVALIDOS, "Los datos enviados no tienen el formato correcto");
    }

    @ExceptionHandler(CredencialesIncorrectasException.class)
    public ResponseEntity<ErrorResponse> manejarCredenciales(CredencialesIncorrectasException excepcion) {
        return responder(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas", excepcion.getMessage());
    }

    @ExceptionHandler(CuentaBloqueadaException.class)
    public ResponseEntity<ErrorResponse> manejarCuentaBloqueada(CuentaBloqueadaException excepcion) {
        return responder(HttpStatus.LOCKED, "Cuenta bloqueada", excepcion.getMessage());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarNoEncontrado(RecursoNoEncontradoException excepcion) {
        return responder(HttpStatus.NOT_FOUND, "No encontrado", excepcion.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> manejarRutaInexistente(NoResourceFoundException excepcion) {
        return responder(HttpStatus.NOT_FOUND, "No encontrado", "La dirección solicitada no existe");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarMetodo(HttpRequestMethodNotSupportedException excepcion) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "Método no permitido", "Esta operación no está disponible");
    }

    @ExceptionHandler(DatoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarDuplicado(DatoDuplicadoException excepcion) {
        List<CampoError> campos = List.of(new CampoError(excepcion.getCampo(), excepcion.getMessage()));
        return responder(HttpStatus.CONFLICT, "Dato duplicado", excepcion.getMessage(), campos);
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ResponseEntity<ErrorResponse> manejarOperacionNoPermitida(OperacionNoPermitidaException excepcion) {
        return responder(HttpStatus.CONFLICT, "Operación no permitida", excepcion.getMessage());
    }

    /** Ocurre, por ejemplo, si dos personas registran el mismo correo en el mismo instante. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(DataIntegrityViolationException excepcion) {
        LOG.warn("La base de datos rechazó la operación: {}", excepcion.getClass().getSimpleName());
        return responder(HttpStatus.CONFLICT, "Conflicto de datos",
                "No se guardó: el dato ya existe o está en uso");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorNoPrevisto(Exception excepcion) {
        LOG.error("Error no previsto", excepcion);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", "Ocurrió un error; intente nuevamente");
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus estado, String error, String mensaje) {
        return responder(estado, error, mensaje, List.of());
    }

    private ResponseEntity<ErrorResponse> responder(
            HttpStatus estado, String error, String mensaje, List<CampoError> campos) {
        return ResponseEntity.status(estado).body(errorResponseFactory.crear(estado, error, mensaje, campos));
    }
}
