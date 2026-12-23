package ec.edu.uteq.gastos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** RF-01: datos para crear una cuenta. */
public record RegistroRequest(
        @NotBlank(message = "Ingrese su nombre completo")
        @Size(max = 100, message = "El nombre puede tener hasta 100 caracteres")
        String nombre,

        @NotNull(message = "Ingrese su correo electrónico")
        @Size(max = 120, message = "El correo puede tener hasta 120 caracteres")
        @Pattern(regexp = "^\\s*[^@\\s]+@[^@\\s]+\\.[^@\\s]+\\s*$",
                message = "Ingrese un correo válido, por ejemplo nombre@correo.com")
        String correo,

        @NotNull(message = "Ingrese una contraseña")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,}$",
                message = "Use al menos 8 caracteres, con letras y números")
        String contrasena,

        @NotNull(message = "Repita la contraseña")
        String confirmacionContrasena) {

    /** SE-02: evita que las contraseñas aparezcan en el log si se imprime la petición. */
    @Override
    public String toString() {
        return "RegistroRequest[correo=" + correo + "]";
    }
}
