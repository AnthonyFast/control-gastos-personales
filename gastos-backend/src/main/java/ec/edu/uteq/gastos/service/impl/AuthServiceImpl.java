package ec.edu.uteq.gastos.service.impl;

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
import ec.edu.uteq.gastos.exception.RecursoNoEncontradoException;
import ec.edu.uteq.gastos.mapper.UsuarioMapper;
import ec.edu.uteq.gastos.repository.RolRepository;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import ec.edu.uteq.gastos.security.JwtService;
import ec.edu.uteq.gastos.service.AuthService;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    /** BCrypt solo procesa los primeros 72 bytes de la contraseña. */
    private static final int MAXIMO_BYTES_CONTRASENA = 72;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper usuarioMapper;
    private final Clock reloj;

    public AuthServiceImpl(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UsuarioMapper usuarioMapper,
            Clock reloj) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.usuarioMapper = usuarioMapper;
        this.reloj = reloj;
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        validarContrasena(request);
        String correo = normalizarCorreo(request.correo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new DatoDuplicadoException("correo", "Ya existe una cuenta con ese correo");
        }
        Rol rol = rolRepository.findByNombre(NombreRol.USUARIO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol de usuario"));
        Usuario usuario = new Usuario(
                request.nombre().trim(),
                correo,
                passwordEncoder.encode(request.contrasena()),
                rol,
                LocalDateTime.now(reloj));
        return usuarioMapper.convertirAResponse(usuarioRepository.save(usuario));
    }

    // Spring deshace la transacción cuando se lanza una excepción. Sin noRollbackFor, el intento
    // fallido no quedaría guardado y la cuenta nunca se bloquearía.
    @Override
    @Transactional(noRollbackFor = CredencialesIncorrectasException.class)
    public LoginResponse autenticar(LoginRequest request) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        // Un usuario desactivado recibe el mismo mensaje que un correo inexistente
        Usuario usuario = usuarioRepository.findByCorreo(normalizarCorreo(request.correo()))
                .filter(Usuario::isActivo)
                .orElseThrow(CredencialesIncorrectasException::new);
        if (usuario.estaBloqueado(ahora)) {
            throw new CuentaBloqueadaException();
        }
        if (!passwordEncoder.matches(request.contrasena(), usuario.getContrasenaHash())) {
            usuario.registrarIntentoFallido(ahora);
            throw new CredencialesIncorrectasException();
        }
        usuario.reiniciarIntentos();
        return new LoginResponse(jwtService.generarToken(usuario), usuario.getRol().getNombre(), usuario.getNombre());
    }

    private void validarContrasena(RegistroRequest request) {
        if (!request.contrasena().equals(request.confirmacionContrasena())) {
            throw new DatoInvalidoException("confirmacionContrasena", "Las contraseñas no coinciden");
        }
        if (request.contrasena().getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_CONTRASENA) {
            throw new DatoInvalidoException("contrasena", "La contraseña es demasiado larga");
        }
    }

    /** La base de datos solo admite correos en minúsculas (ck_usuario_correo). */
    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
