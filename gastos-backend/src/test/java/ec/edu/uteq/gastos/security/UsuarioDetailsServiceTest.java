package ec.edu.uteq.gastos.security;

import static ec.edu.uteq.gastos.DatosPrueba.CORREO;
import static ec.edu.uteq.gastos.DatosPrueba.HASH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class UsuarioDetailsServiceTest {

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final UsuarioDetailsService usuarioDetailsService = new UsuarioDetailsService(usuarioRepository);

    @Test
    @DisplayName("RF-02: carga las credenciales del usuario por su correo")
    void loadUserByUsername_correoRegistrado_devuelveUsuario() {
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(DatosPrueba.crearUsuario(1L)));

        UserDetails usuario = usuarioDetailsService.loadUserByUsername(CORREO);

        assertEquals(CORREO, usuario.getUsername());
        assertEquals(HASH, usuario.getPassword());
        assertTrue(usuario.isEnabled());
    }

    @Test
    @DisplayName("RF-02: un correo no registrado lanza una excepción")
    void loadUserByUsername_correoInexistente_lanzaExcepcion() {
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> usuarioDetailsService.loadUserByUsername(CORREO));
    }
}
