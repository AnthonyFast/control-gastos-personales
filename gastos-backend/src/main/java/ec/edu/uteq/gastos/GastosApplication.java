package ec.edu.uteq.gastos;

import ec.edu.uteq.gastos.config.AppConfig;
import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GastosApplication {

    public static void main(String[] args) {
        // DA-11: «hoy» debe significar lo mismo en el backend y en la base de datos
        TimeZone.setDefault(TimeZone.getTimeZone(AppConfig.ZONA_HORARIA));
        SpringApplication.run(GastosApplication.class, args);
    }
}
