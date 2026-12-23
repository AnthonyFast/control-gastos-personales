package ec.edu.uteq.gastos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.dto.request.CategoriaRequest;
import ec.edu.uteq.gastos.dto.request.EstadoRequest;
import ec.edu.uteq.gastos.dto.response.CategoriaResponse;
import ec.edu.uteq.gastos.entity.NombreTipo;
import ec.edu.uteq.gastos.security.UsuarioAutenticado;
import ec.edu.uteq.gastos.service.CategoriaService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CategoriaControllerTest {

    private static final CategoriaRequest REQUEST =
            new CategoriaRequest("Mascotas", NombreTipo.GASTO, "#8D6E63", "pets");
    private static final CategoriaResponse RESPUESTA =
            new CategoriaResponse(13L, "Mascotas", NombreTipo.GASTO, "#8D6E63", "pets", false, true);

    private final CategoriaService categoriaService = mock(CategoriaService.class);
    private final CategoriaController controlador = new CategoriaController(categoriaService);
    private final AdminCategoriaController controladorAdmin = new AdminCategoriaController(categoriaService);
    private final UsuarioAutenticado usuario = new UsuarioAutenticado(DatosPrueba.crearUsuario(2L));

    @Test
    @DisplayName("SE-03 y AP-05: usa el id del token y responde 200, 201 y 204")
    void categoriasPropias_respondeCodigosDeLaApi() {
        when(categoriaService.listar(NombreTipo.GASTO, 2L)).thenReturn(List.of(RESPUESTA));
        when(categoriaService.crear(REQUEST, 2L)).thenReturn(RESPUESTA);
        when(categoriaService.editar(13L, REQUEST, 2L)).thenReturn(RESPUESTA);

        assertEquals(List.of(RESPUESTA), controlador.listar(NombreTipo.GASTO, usuario).getBody());
        assertEquals(201, controlador.crear(REQUEST, usuario).getStatusCode().value());
        assertEquals(RESPUESTA, controlador.editar(13L, REQUEST, usuario).getBody());
        assertEquals(204, controlador.eliminar(13L, 5L, usuario).getStatusCode().value());
        verify(categoriaService).eliminar(13L, 5L, 2L);
    }

    @Test
    @DisplayName("RF-06: el administrador lista, crea, edita y cambia el estado de las predeterminadas")
    void categoriasPredeterminadas_delegaEnElServicio() {
        when(categoriaService.listarPredeterminadas()).thenReturn(List.of(RESPUESTA));
        when(categoriaService.crearPredeterminada(REQUEST)).thenReturn(RESPUESTA);
        when(categoriaService.editarPredeterminada(13L, REQUEST)).thenReturn(RESPUESTA);
        when(categoriaService.cambiarEstadoPredeterminada(13L, false)).thenReturn(RESPUESTA);

        assertEquals(List.of(RESPUESTA), controladorAdmin.listar().getBody());
        assertEquals(201, controladorAdmin.crear(REQUEST).getStatusCode().value());
        assertEquals(RESPUESTA, controladorAdmin.editar(13L, REQUEST).getBody());
        assertEquals(RESPUESTA, controladorAdmin.cambiarEstado(13L, new EstadoRequest(false)).getBody());
    }
}
