package ec.edu.uteq.gastos.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {

    public static final ZoneId ZONA_HORARIA = ZoneId.of("America/Guayaquil");

    /** El reloj se inyecta para poder probar el bloqueo de 15 minutos sin esperar. */
    @Bean
    public Clock reloj() {
        return Clock.system(ZONA_HORARIA);
    }

    /** RNF-07: las contraseñas se guardan solo con BCrypt. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
