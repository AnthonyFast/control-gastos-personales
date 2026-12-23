package ec.edu.uteq.gastos.dto.request;

import jakarta.validation.constraints.NotBlank;

/** RF-02: credenciales para iniciar sesión. */
public record LoginRequest(
        @NotBlank(message = "Ingrese su correo electrónico")
        String correo,

        @NotBlank(message = "Ingrese su contraseña")
        String contrasena) {

    /** SE-02: evita que la contraseña aparezca en el log si se imprime la petición. */
    @Override
    public String toString() {
        return "LoginRequest[correo=" + correo + "]";
    }
}
