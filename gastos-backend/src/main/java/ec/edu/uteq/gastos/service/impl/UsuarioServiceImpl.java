package ec.edu.uteq.gastos.service.impl;

import ec.edu.uteq.gastos.dto.response.UsuarioResponse;
import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.entity.Rol;
import ec.edu.uteq.gastos.entity.Usuario;
import ec.edu.uteq.gastos.exception.OperacionNoPermitidaException;
import ec.edu.uteq.gastos.exception.RecursoNoEncontradoException;
import ec.edu.uteq.gastos.mapper.UsuarioMapper;
import ec.edu.uteq.gastos.repository.RolRepository;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import ec.edu.uteq.gastos.service.UsuarioService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final String NOMBRE_ADMINISTRADOR = "Administrador";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;
    private final Clock reloj;

    public UsuarioServiceImpl(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            UsuarioMapper usuarioMapper,
            Clock reloj) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioMapper = usuarioMapper;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String buscar) {
        String texto = buscar == null ? "" : buscar.trim();
        return usuarioRepository
                .findByNombreContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByNombreAsc(texto, texto)
                .stream()
                .map(usuarioMapper::convertirAResponse)
                .toList();
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarEstado(Long usuarioId, boolean activo, Long administradorId) {
        // Si se desactivara a sí mismo, el sistema podría quedarse sin nadie que lo administre
        if (!activo && usuarioId.equals(administradorId)) {
            throw new OperacionNoPermitidaException("No puede desactivar su propia cuenta");
        }
        Usuario usuario = usuarioRepository.findWithRolById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (activo) {
            usuario.activar();
        } else {
            usuario.desactivar();
        }
        return usuarioMapper.convertirAResponse(usuario);
    }

    @Override
    @Transactional
    public boolean crearAdministradorInicial(String correo, String contrasena) {
        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            return false;
        }
        Rol rol = rolRepository.findByNombre(NombreRol.ADMINISTRADOR)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol de administrador"));
        usuarioRepository.save(new Usuario(
                NOMBRE_ADMINISTRADOR,
                correoNormalizado,
                passwordEncoder.encode(contrasena),
                rol,
                LocalDateTime.now(reloj)));
        return true;
    }
}
