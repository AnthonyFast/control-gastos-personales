package ec.edu.uteq.gastos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.dto.request.LoginRequest;
import ec.edu.uteq.gastos.dto.request.RegistroRequest;
import ec.edu.uteq.gastos.dto.response.LoginResponse;
import ec.edu.uteq.gastos.dto.response.UsuarioResponse;
import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class AuthControllerTest {

    private final AuthService authService = mock(AuthService.class);
    private final AuthController authController = new AuthController(authService);

    @Test
    @DisplayName("RF-01 y AP-05: crear una cuenta responde 201")
    void registrar_datosValidos_responde201() {
        RegistroRequest request =
                new RegistroRequest("María León", DatosPrueba.CORREO, "Prueba123", "Prueba123");
        UsuarioResponse usuario = new UsuarioResponse(
                1L, "María León", DatosPrueba.CORREO, NombreRol.USUARIO, true, DatosPrueba.AHORA);
        when(authService.registrar(request)).thenReturn(usuario);

        ResponseEntity<UsuarioResponse> respuesta = authController.registrar(request);

        assertEquals(201, respuesta.getStatusCode().value());
        assertEquals(usuario, respuesta.getBody());
    }

    @Test
    @DisplayName("RF-02: iniciar sesión responde 200 con el token")
    void iniciarSesion_credencialesCorrectas_responde200() {
        LoginRequest request = new LoginRequest(DatosPrueba.CORREO, "Prueba123");
        LoginResponse sesion = new LoginResponse("token", NombreRol.USUARIO, "María León");
        when(authService.autenticar(request)).thenReturn(sesion);

        ResponseEntity<LoginResponse> respuesta = authController.iniciarSesion(request);

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals(sesion, respuesta.getBody());
    }

    @Test
    @DisplayName("SE-02: las contraseñas no aparecen al imprimir las peticiones")
    void toString_peticiones_ocultanLaContrasena() {
        assertEquals("LoginRequest[correo=a@b.com]", new LoginRequest("a@b.com", "Prueba123").toString());
        assertEquals("RegistroRequest[correo=a@b.com]",
                new RegistroRequest("Ana", "a@b.com", "Prueba123", "Prueba123").toString());
    }
}
