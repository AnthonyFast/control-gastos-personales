package ec.edu.uteq.gastos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Datos del administrador inicial (ADMIN_CORREO y ADMIN_PASSWORD). */
@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(String correo, String contrasena) {

    public boolean estaCompleta() {
        return correo != null && !correo.isBlank() && contrasena != null && !contrasena.isBlank();
    }
}
