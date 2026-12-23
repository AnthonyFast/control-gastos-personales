package ec.edu.uteq.gastos.security;

import ec.edu.uteq.gastos.entity.Usuario;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import java.util.Optional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(UsuarioAutenticado::new)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    /** DA-09: solo devuelve usuarios activos, para que una desactivación surta efecto de inmediato. */
    @Transactional(readOnly = true)
    public Optional<UsuarioAutenticado> obtenerActivoPorId(Long usuarioId) {
        return usuarioRepository.findWithRolById(usuarioId)
                .filter(Usuario::isActivo)
                .map(UsuarioAutenticado::new);
    }
}
