package ec.edu.uteq.gastos.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.uteq.gastos.exception.ErrorResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Responde los errores 401 y 403 con el mismo formato que el resto de la API.
 * Ocurren en los filtros, antes de llegar a los controladores, y GlobalExceptionHandler no los ve.
 */
@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final ErrorResponseFactory errorResponseFactory;

    public SecurityErrorHandler(ObjectMapper objectMapper, ErrorResponseFactory errorResponseFactory) {
        this.objectMapper = objectMapper;
        this.errorResponseFactory = errorResponseFactory;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException excepcion) throws IOException {
        escribir(response, HttpStatus.UNAUTHORIZED, "No autenticado", "Su sesión expiró; inicie sesión nuevamente");
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException excepcion) throws IOException {
        escribir(response, HttpStatus.FORBIDDEN, "Acceso denegado", "No tiene permiso para realizar esta acción");
    }

    private void escribir(HttpServletResponse response, HttpStatus estado, String error, String mensaje)
            throws IOException {
        response.setStatus(estado.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), errorResponseFactory.crear(estado, error, mensaje));
    }
}
