package ec.edu.uteq.gastos.mapper;

import ec.edu.uteq.gastos.dto.response.UsuarioResponse;
import ec.edu.uteq.gastos.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponse convertirAResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol().getNombre(),
                usuario.isActivo(),
                usuario.getFechaRegistro());
    }
}
