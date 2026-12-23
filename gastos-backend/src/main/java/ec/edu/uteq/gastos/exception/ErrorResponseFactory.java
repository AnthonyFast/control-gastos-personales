package ec.edu.uteq.gastos.exception;

import ec.edu.uteq.gastos.dto.response.ErrorResponse;
import ec.edu.uteq.gastos.dto.response.ErrorResponse.CampoError;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Arma las respuestas de error, para que todas tengan la misma estructura. */
@Component
public class ErrorResponseFactory {

    private final Clock reloj;

    public ErrorResponseFactory(Clock reloj) {
        this.reloj = reloj;
    }

    public ErrorResponse crear(HttpStatus estado, String error, String mensaje) {
        return crear(estado, error, mensaje, List.of());
    }

    public ErrorResponse crear(HttpStatus estado, String error, String mensaje, List<CampoError> campos) {
        LocalDateTime fecha = LocalDateTime.now(reloj).truncatedTo(ChronoUnit.SECONDS);
        return new ErrorResponse(fecha, estado.value(), error, mensaje, campos);
    }
}
