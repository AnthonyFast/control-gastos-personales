package ec.edu.uteq.gastos.dto.response;

import ec.edu.uteq.gastos.entity.NombreRol;
import java.time.LocalDateTime;

/** Datos visibles de una cuenta. Nunca incluye la contraseña ni datos financieros (RF-05, RNF-07). */
public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        NombreRol rol,
        boolean activo,
        LocalDateTime fechaRegistro) {
}
