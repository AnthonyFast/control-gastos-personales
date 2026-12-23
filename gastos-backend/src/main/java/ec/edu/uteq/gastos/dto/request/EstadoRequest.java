package ec.edu.uteq.gastos.dto.request;

import jakarta.validation.constraints.NotNull;

/** Nuevo estado de un registro: true lo activa y false lo desactiva. */
public record EstadoRequest(
        @NotNull(message = "Indique si se activa o se desactiva")
        Boolean activo) {
}
