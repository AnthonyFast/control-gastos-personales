package ec.edu.uteq.gastos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.dto.request.EstadoRequest;
import ec.edu.uteq.gastos.dto.response.UsuarioResponse;
import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.security.UsuarioAutenticado;
import ec.edu.uteq.gastos.service.UsuarioService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AdminUsuarioControllerTest {

    private static final UsuarioResponse USUARIO = new UsuarioResponse(
            2L, "María León", DatosPrueba.CORREO, NombreRol.USUARIO, false, DatosPrueba.AHORA);

    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final AdminUsuarioController controlador = new AdminUsuarioController(usuarioService);

    @Test
    @DisplayName("RF-05: devuelve el listado de usuarios")
    void listar_devuelveUsuarios() {
        when(usuarioService.listar("leon")).thenReturn(List.of(USUARIO));

        assertEquals(List.of(USUARIO), controlador.listar("leon").getBody());
    }

    @Test
    @DisplayName("SE-03: el id del administrador se toma del token")
    void cambiarEstado_usaElIdDelToken() {
        UsuarioAutenticado administrador =
                new UsuarioAutenticado(DatosPrueba.crearCuenta(1L, NombreRol.ADMINISTRADOR));
        when(usuarioService.cambiarEstado(2L, false, 1L)).thenReturn(USUARIO);

        assertEquals(USUARIO, controlador.cambiarEstado(2L, new EstadoRequest(false), administrador).getBody());
    }
}
