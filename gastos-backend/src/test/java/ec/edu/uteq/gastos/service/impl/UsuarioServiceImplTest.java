package ec.edu.uteq.gastos.service.impl;

import static ec.edu.uteq.gastos.DatosPrueba.CORREO;
import static ec.edu.uteq.gastos.DatosPrueba.HASH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.entity.Rol;
import ec.edu.uteq.gastos.entity.Usuario;
import ec.edu.uteq.gastos.exception.OperacionNoPermitidaException;
import ec.edu.uteq.gastos.exception.RecursoNoEncontradoException;
import ec.edu.uteq.gastos.mapper.UsuarioMapper;
import ec.edu.uteq.gastos.repository.RolRepository;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

class UsuarioServiceImplTest {

    private static final Long ADMINISTRADOR_ID = 1L;
    private static final Long USUARIO_ID = 2L;

    private UsuarioRepository usuarioRepository;
    private RolRepository rolRepository;
    private PasswordEncoder passwordEncoder;
    private UsuarioServiceImpl usuarioService;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        rolRepository = mock(RolRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        usuarioService = new UsuarioServiceImpl(usuarioRepository, rolRepository, passwordEncoder,
                new UsuarioMapper(), DatosPrueba.RELOJ);
    }

    @Test
    @DisplayName("RF-05: busca por nombre o correo sin los espacios sobrantes")
    void listar_conTexto_buscaPorNombreOCorreo() {
        when(usuarioRepository
                .findByNombreContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByNombreAsc("leon", "leon"))
                .thenReturn(List.of(DatosPrueba.crearUsuario(USUARIO_ID)));

        assertEquals(CORREO, usuarioService.listar(" leon ").get(0).correo());
    }

    @Test
    @DisplayName("RF-05: sin texto de búsqueda lista a todos")
    void listar_sinTexto_listaTodos() {
        usuarioService.listar(null);

        verify(usuarioRepository)
                .findByNombreContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByNombreAsc("", "");
    }

    @Test
    @DisplayName("RF-05: el administrador desactiva y vuelve a activar a un usuario")
    void cambiarEstado_otroUsuario_cambiaElEstado() {
        when(usuarioRepository.findWithRolById(USUARIO_ID))
                .thenReturn(Optional.of(DatosPrueba.crearUsuario(USUARIO_ID)));

        assertFalse(usuarioService.cambiarEstado(USUARIO_ID, false, ADMINISTRADOR_ID).activo());
        assertTrue(usuarioService.cambiarEstado(USUARIO_ID, true, ADMINISTRADOR_ID).activo());
    }

    @Test
    @DisplayName("RF-05: el administrador no puede desactivar su propia cuenta")
    void cambiarEstado_cuentaPropia_lanzaExcepcion() {
        assertThrows(OperacionNoPermitidaException.class,
                () -> usuarioService.cambiarEstado(ADMINISTRADOR_ID, false, ADMINISTRADOR_ID));
    }

    @Test
    @DisplayName("RF-05: no se puede cambiar el estado de un usuario inexistente")
    void cambiarEstado_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findWithRolById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> usuarioService.cambiarEstado(99L, false, ADMINISTRADOR_ID));
    }

    @Test
    @DisplayName("DA-02: crea el administrador inicial con la contraseña cifrada")
    void crearAdministradorInicial_noExiste_loCrea() {
        when(rolRepository.findByNombre(NombreRol.ADMINISTRADOR))
                .thenReturn(Optional.of(new Rol(NombreRol.ADMINISTRADOR)));
        when(passwordEncoder.encode("Admin12345")).thenReturn(HASH);

        assertTrue(usuarioService.crearAdministradorInicial("Admin@Gastos.com", "Admin12345"));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(guardado.capture());
        assertEquals("admin@gastos.com", guardado.getValue().getCorreo());
        assertEquals(HASH, guardado.getValue().getContrasenaHash());
        assertEquals(NombreRol.ADMINISTRADOR, guardado.getValue().getRol().getNombre());
    }

    @Test
    @DisplayName("DA-02: no repite el administrador inicial si ya existe")
    void crearAdministradorInicial_yaExiste_noHaceNada() {
        when(usuarioRepository.existsByCorreo("admin@gastos.com")).thenReturn(true);

        assertFalse(usuarioService.crearAdministradorInicial("admin@gastos.com", "Admin12345"));

        verify(usuarioRepository, never()).save(any());
    }
}
