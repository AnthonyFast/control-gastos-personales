package ec.edu.uteq.gastos.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import ec.edu.uteq.gastos.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DataInitializerTest {

    private final UsuarioService usuarioService = mock(UsuarioService.class);

    @Test
    @DisplayName("DA-02: al arrancar pide crear el administrador configurado")
    void run_conDatos_creaAdministrador() {
        new DataInitializer(new AdminProperties("admin@gastos.com", "Admin12345"), usuarioService).run(null);

        verify(usuarioService).crearAdministradorInicial("admin@gastos.com", "Admin12345");
    }

    @Test
    @DisplayName("DA-02: sin correo o contraseña no crea ningún administrador")
    void run_sinDatos_noCreaAdministrador() {
        new DataInitializer(new AdminProperties("admin@gastos.com", " "), usuarioService).run(null);
        new DataInitializer(new AdminProperties("", "Admin12345"), usuarioService).run(null);

        verify(usuarioService, never()).crearAdministradorInicial(any(), any());
    }
}
