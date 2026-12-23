package ec.edu.uteq.gastos.dto.response;

import ec.edu.uteq.gastos.entity.NombreRol;

/** RF-02: sesión iniciada. El rol permite al frontend elegir la pantalla inicial. */
public record LoginResponse(String token, NombreRol rol, String nombre) {
}
