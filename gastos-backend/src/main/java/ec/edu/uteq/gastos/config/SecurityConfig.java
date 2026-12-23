package ec.edu.uteq.gastos.config;

import ec.edu.uteq.gastos.security.JwtAuthenticationFilter;
import ec.edu.uteq.gastos.security.JwtService;
import ec.edu.uteq.gastos.security.SecurityErrorHandler;
import ec.edu.uteq.gastos.security.UsuarioDetailsService;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** RF-04: reglas de acceso de la API (tabla 8 del documento de arquitectura). */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ROL_USUARIO = "USUARIO";
    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";

    private static final String[] RUTAS_PUBLICAS = {
        "/api/v1/auth/**", "/api/docs/**", "/api/swagger-ui/**", "/api/v3/api-docs/**"
    };

    private static final String[] RUTAS_USUARIO = {
        "/api/v1/categorias/**", "/api/v1/ingresos/**", "/api/v1/gastos/**", "/api/v1/presupuestos/**",
        "/api/v1/alertas/**", "/api/v1/panel/**", "/api/v1/reportes/**"
    };

    @Bean
    public SecurityFilterChain cadenaSeguridad(
            HttpSecurity http,
            JwtService jwtService,
            UsuarioDetailsService usuarioDetailsService,
            SecurityErrorHandler securityErrorHandler) throws Exception {
        // El filtro no es un bean: si lo fuera, Spring Boot lo ejecutaría también fuera de esta cadena
        JwtAuthenticationFilter filtroJwt = new JwtAuthenticationFilter(jwtService, usuarioDetailsService);
        return http
                // El token viaja en una cabecera y no en cookies, por lo que CSRF no aplica
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(RUTAS_PUBLICAS).permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole(ROL_ADMINISTRADOR)
                        .requestMatchers(RUTAS_USUARIO).hasRole(ROL_USUARIO)
                        .anyRequest().denyAll())
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler))
                .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
