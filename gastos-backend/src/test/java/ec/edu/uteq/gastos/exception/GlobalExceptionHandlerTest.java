package ec.edu.uteq.gastos.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.dto.response.ErrorResponse;
import ec.edu.uteq.gastos.dto.response.ErrorResponse.CampoError;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler manejador =
            new GlobalExceptionHandler(new ErrorResponseFactory(DatosPrueba.RELOJ));

    @Test
    @DisplayName("RNF-03: los datos inválidos responden 400 con un solo mensaje por campo")
    void manejarValidacion_variosErrores_unMensajePorCampo() {
        // Preparar
        BindingResult resultado = mock(BindingResult.class);
        when(resultado.getFieldErrors()).thenReturn(List.of(
                new FieldError("request", "nombre", "Ingrese su nombre completo"),
                new FieldError("request", "nombre", "Otro mensaje"),
                new FieldError("request", "correo", "Ingrese un correo válido")));
        MethodArgumentNotValidException excepcion = mock(MethodArgumentNotValidException.class);
        when(excepcion.getBindingResult()).thenReturn(resultado);

        // Ejecutar
        ResponseEntity<ErrorResponse> respuesta = manejador.manejarValidacion(excepcion);

        // Verificar
        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals(List.of(
                new CampoError("nombre", "Ingrese su nombre completo"),
                new CampoError("correo", "Ingrese un correo válido")), respuesta.getBody().campos());
    }

    @Test
    @DisplayName("RF-02: credenciales incorrectas responde 401 y cuenta bloqueada, 423")
    void manejarInicioSesion_respondeCodigosDeLaArquitectura() {
        verificar(401, "Correo o contraseña incorrectos",
                manejador.manejarCredenciales(new CredencialesIncorrectasException()));
        verificar(423, "Cuenta bloqueada temporalmente; intente en 15 minutos",
                manejador.manejarCuentaBloqueada(new CuentaBloqueadaException()));
    }

    @Test
    @DisplayName("ER-02: las excepciones propias conservan su mensaje y su campo")
    void manejarExcepcionesPropias_respondeCodigoYCampo() {
        verificar(404, "Usuario no encontrado",
                manejador.manejarNoEncontrado(new RecursoNoEncontradoException("Usuario no encontrado")));
        verificar(409, "No puede desactivar su propia cuenta", manejador.manejarOperacionNoPermitida(
                new OperacionNoPermitidaException("No puede desactivar su propia cuenta")));
        assertEquals(List.of(new CampoError("correo", "Repetido")),
                manejador.manejarDuplicado(new DatoDuplicadoException("correo", "Repetido")).getBody().campos());
        assertEquals(List.of(new CampoError("contrasena", "Larga")),
                manejador.manejarDatoInvalido(new DatoInvalidoException("contrasena", "Larga")).getBody().campos());
    }

    @Test
    @DisplayName("RNF-03: los errores técnicos no muestran su detalle al usuario")
    void manejarErrorNoPrevisto_ocultaElDetalle() {
        ErrorResponse interno = manejador.manejarErrorNoPrevisto(new IllegalStateException("SELECT secreto")).getBody();
        ErrorResponse integridad =
                manejador.manejarIntegridad(new DataIntegrityViolationException("uq_usuario_correo")).getBody();

        assertEquals(500, interno.estado());
        assertEquals("Ocurrió un error; intente nuevamente", interno.mensaje());
        assertEquals(409, integridad.estado());
        assertTrue(integridad.campos().isEmpty());
    }

    private void verificar(int codigo, String mensaje, ResponseEntity<ErrorResponse> respuesta) {
        assertEquals(codigo, respuesta.getStatusCode().value());
        assertEquals(codigo, respuesta.getBody().estado());
        assertEquals(mensaje, respuesta.getBody().mensaje());
    }
}
