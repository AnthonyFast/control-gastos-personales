package ec.edu.uteq.gastos.security;

import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.entity.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuario que hace la petición. Los controladores toman de aquí su id (SE-03). */
public class UsuarioAutenticado implements UserDetails {

    private static final long serialVersionUID = 1L;
    private static final String PREFIJO_ROL = "ROLE_";

    private final Long id;
    private final String correo;
    private final String contrasenaHash;
    private final NombreRol rol;
    private final boolean activo;

    public UsuarioAutenticado(Usuario usuario) {
        this.id = usuario.getId();
        this.correo = usuario.getCorreo();
        this.contrasenaHash = usuario.getContrasenaHash();
        this.rol = usuario.getRol().getNombre();
        this.activo = usuario.isActivo();
    }

    public Long getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(PREFIJO_ROL + rol.name()));
    }

    @Override
    public String getPassword() {
        return contrasenaHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
