package ec.edu.uteq.gastos.service.impl;

import static ec.edu.uteq.gastos.DatosPrueba.AHORA;
import static ec.edu.uteq.gastos.DatosPrueba.CORREO;
import static ec.edu.uteq.gastos.DatosPrueba.HASH;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.dto.request.LoginRequest;
import ec.edu.uteq.gastos.dto.request.RegistroRequest;
import ec.edu.uteq.gastos.dto.response.LoginResponse;
import ec.edu.uteq.gastos.dto.response.UsuarioResponse;
import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.entity.Rol;
import ec.edu.uteq.gastos.entity.Usuario;
import ec.edu.uteq.gastos.exception.CredencialesIncorrectasException;
import ec.edu.uteq.gastos.exception.CuentaBloqueadaException;
import ec.edu.uteq.gastos.exception.DatoDuplicadoException;
import ec.edu.uteq.gastos.exception.DatoInvalidoException;
import ec.edu.uteq.gastos.mapper.UsuarioMapper;
import ec.edu.uteq.gastos.repository.RolRepository;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import ec.edu.uteq.gastos.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

class AuthServiceImplTest {

    private static final String CONTRASENA = "Prueba123";
    private static final LoginRequest LOGIN = new LoginRequest(CORREO, CONTRASENA);

    private UsuarioRepository usuarioRepository;
    private RolRepository rolRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthServiceImpl authService;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        rolRepository = mock(RolRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authService = new AuthServiceImpl(usuarioRepository, rolRepository, passwordEncoder, jwtService,
                new UsuarioMapper(), DatosPrueba.RELOJ);
    }

    @Test
    @DisplayName("RF-01 y RNF-07: registra al usuario con rol USUARIO, correo en minúsculas y contraseña cifrada")
    void registrar_datosValidos_guardaUsuario() {
        // Preparar
        when(rolRepository.findByNombre(NombreRol.USUARIO)).thenReturn(Optional.of(new Rol(NombreRol.USUARIO)));
        when(passwordEncoder.encode(CONTRASENA)).thenReturn(HASH);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(llamada -> llamada.getArgument(0));

        // Ejecutar
        UsuarioResponse respuesta = authService.registrar(
                new RegistroRequest(" María León ", " Maria.Leon@Ejemplo.com ", CONTRASENA, CONTRASENA));

        // Verificar
        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(guardado.capture());
        assertEquals("María León", guardado.getValue().getNombre());
        assertEquals(CORREO, guardado.getValue().getCorreo());
        assertEquals(HASH, guardado.getValue().getContrasenaHash());
        assertEquals(AHORA, guardado.getValue().getFechaRegistro());
        assertEquals(NombreRol.USUARIO, respuesta.rol());
        assertTrue(respuesta.activo());
    }

    @Test
    @DisplayName("RF-01: rechaza un correo ya registrado")
    void registrar_correoRepetido_lanzaExcepcion() {
        when(usuarioRepository.existsByCorreo(CORREO)).thenReturn(true);
        RegistroRequest request = new RegistroRequest("María León", CORREO, CONTRASENA, CONTRASENA);

        DatoDuplicadoException excepcion =
                assertThrows(DatoDuplicadoException.class, () -> authService.registrar(request));

        assertEquals("correo", excepcion.getCampo());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("RF-01: la contraseña debe coincidir con su confirmación")
    void registrar_confirmacionDistinta_lanzaExcepcion() {
        RegistroRequest request = new RegistroRequest("María León", CORREO, CONTRASENA, "Prueba124");

        DatoInvalidoException excepcion =
                assertThrows(DatoInvalidoException.class, () -> authService.registrar(request));

        assertEquals("confirmacionContrasena", excepcion.getCampo());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("RNF-07: rechaza contraseñas de más de 72 bytes, que BCrypt recortaría")
    void registrar_contrasenaDemasiadoLarga_lanzaExcepcion() {
        // 36 letras ñ ocupan 72 bytes; con el número, son 73
        String contrasena = "ñ".repeat(36) + "1";
        RegistroRequest request = new RegistroRequest("María León", CORREO, contrasena, contrasena);

        DatoInvalidoException excepcion =
                assertThrows(DatoInvalidoException.class, () -> authService.registrar(request));

        assertEquals("contrasena", excepcion.getCampo());
    }

    @Test
    @DisplayName("RF-02: con credenciales correctas entrega el token y reinicia los intentos")
    void autenticar_credencialesCorrectas_devuelveToken() {
        // Preparar
        Usuario usuario = prepararUsuario(true);
        usuario.registrarIntentoFallido(AHORA);
        when(jwtService.generarToken(usuario)).thenReturn("token");

        // Ejecutar
        LoginResponse respuesta = authService.autenticar(new LoginRequest(" Maria.Leon@Ejemplo.com ", CONTRASENA));

        // Verificar
        assertEquals(new LoginResponse("token", NombreRol.USUARIO, "María León"), respuesta);
        assertEquals(0, usuario.getIntentosFallidos());
    }

    @Test
    @DisplayName("RF-02: una contraseña incorrecta suma un intento")
    void autenticar_contrasenaIncorrecta_sumaIntento() {
        Usuario usuario = prepararUsuario(false);

        assertThrows(CredencialesIncorrectasException.class, () -> authService.autenticar(LOGIN));

        assertEquals(1, usuario.getIntentosFallidos());
        verify(jwtService, never()).generarToken(any());
    }

    @Test
    @DisplayName("RF-02: tras cinco fallos la cuenta se bloquea, aunque después se use la contraseña correcta")
    void autenticar_cincoFallos_bloqueaCuenta() {
        // Preparar
        Usuario usuario = prepararUsuario(false);
        for (int intento = 0; intento < Usuario.MAXIMO_INTENTOS; intento++) {
            assertThrows(CredencialesIncorrectasException.class, () -> authService.autenticar(LOGIN));
        }
        when(passwordEncoder.matches(CONTRASENA, HASH)).thenReturn(true);

        // Ejecutar y verificar
        assertThrows(CuentaBloqueadaException.class, () -> authService.autenticar(LOGIN));
        assertEquals(AHORA.plusMinutes(15), usuario.getBloqueadoHasta());
    }

    @Test
    @DisplayName("RF-02: con el bloqueo vencido se puede volver a entrar")
    void autenticar_bloqueoVencido_permiteEntrar() {
        Usuario usuario = prepararUsuario(true);
        for (int intento = 0; intento < Usuario.MAXIMO_INTENTOS; intento++) {
            usuario.registrarIntentoFallido(AHORA.minusMinutes(20));
        }

        assertNotNull(authService.autenticar(LOGIN));

        assertEquals(0, usuario.getIntentosFallidos());
        assertNull(usuario.getBloqueadoHasta());
    }

    @Test
    @DisplayName("RF-02 y RF-05: un correo inexistente y un usuario desactivado reciben el mismo mensaje")
    void autenticar_inexistenteODesactivado_mismoMensaje() {
        when(usuarioRepository.findByCorreo("nadie@ejemplo.com")).thenReturn(Optional.empty());
        prepararUsuario(true).desactivar();

        CredencialesIncorrectasException inexistente = assertThrows(CredencialesIncorrectasException.class,
                () -> authService.autenticar(new LoginRequest("nadie@ejemplo.com", CONTRASENA)));
        CredencialesIncorrectasException desactivado = assertThrows(CredencialesIncorrectasException.class,
                () -> authService.autenticar(LOGIN));

        assertEquals(inexistente.getMessage(), desactivado.getMessage());
    }

    @Test
    @DisplayName("RF-02: el intento fallido se guarda aunque se lance la excepción")
    void autenticar_transaccion_noDeshaceElIntentoFallido() throws NoSuchMethodException {
        Transactional transaccion = AuthServiceImpl.class
                .getMethod("autenticar", LoginRequest.class)
                .getAnnotation(Transactional.class);

        assertArrayEquals(new Class<?>[] {CredencialesIncorrectasException.class}, transaccion.noRollbackFor());
    }

    private Usuario prepararUsuario(boolean contrasenaCorrecta) {
        Usuario usuario = DatosPrueba.crearUsuario(1L);
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches(CONTRASENA, HASH)).thenReturn(contrasenaCorrecta);
        return usuario;
    }
}
