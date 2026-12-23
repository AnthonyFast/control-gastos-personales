package ec.edu.uteq.gastos.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuración del token: clave secreta (JWT_SECRET) y tiempo de vigencia. */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secreto, Duration vigencia) {
}
