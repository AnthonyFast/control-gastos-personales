package ec.edu.uteq.gastos.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/** Estructura única de los errores de la API (sección 5.6 del documento de arquitectura). */
public record ErrorResponse(
        LocalDateTime fecha,
        int estado,
        String error,
        String mensaje,
        List<CampoError> campos) {

    /** Error de un campo del formulario, para mostrarlo junto a él (RNF-03). */
    public record CampoError(String campo, String mensaje) {
    }
}
