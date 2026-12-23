package ec.edu.uteq.gastos;

import ec.edu.uteq.gastos.config.AppConfig;
import ec.edu.uteq.gastos.entity.Categoria;
import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.entity.NombreTipo;
import ec.edu.uteq.gastos.entity.Rol;
import ec.edu.uteq.gastos.entity.TipoCategoria;
import ec.edu.uteq.gastos.entity.Usuario;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import org.springframework.test.util.ReflectionTestUtils;

/** Objetos que comparten las pruebas. */
public final class DatosPrueba {

    public static final Instant INSTANTE = Instant.parse("2026-12-22T15:00:00Z");
    public static final Clock RELOJ = Clock.fixed(INSTANTE, AppConfig.ZONA_HORARIA);
    public static final LocalDateTime AHORA = LocalDateTime.now(RELOJ);
    public static final String CORREO = "maria.leon@ejemplo.com";
    public static final String HASH = "hash-de-la-contrasena";

    private DatosPrueba() {
    }

    public static Usuario crearUsuario(Long id) {
        return crearCuenta(id, NombreRol.USUARIO);
    }

    public static Usuario crearCuenta(Long id, NombreRol rol) {
        Usuario usuario = new Usuario("María León", CORREO, HASH, new Rol(rol), AHORA);
        ReflectionTestUtils.setField(usuario, "id", id);
        return usuario;
    }

    public static Categoria crearCategoria(Long id, String nombre, NombreTipo tipo, Usuario usuario) {
        Categoria categoria = new Categoria(nombre, new TipoCategoria(tipo), "#00897B", "fitness_center", usuario);
        ReflectionTestUtils.setField(categoria, "id", id);
        return categoria;
    }
}
