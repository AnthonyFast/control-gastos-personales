package ec.edu.uteq.gastos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** RNF-18: documentación de la API, con el token Bearer para probar los endpoints protegidos. */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_TOKEN = "token";

    @Bean
    public OpenAPI documentacionApi() {
        SecurityScheme esquema = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");
        return new OpenAPI()
                .info(new Info()
                        .title("API de control de gastos personales")
                        .version("v1"))
                .components(new Components().addSecuritySchemes(ESQUEMA_TOKEN, esquema))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_TOKEN));
    }
}
