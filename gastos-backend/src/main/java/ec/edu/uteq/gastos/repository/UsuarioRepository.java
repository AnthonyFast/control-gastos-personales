package ec.edu.uteq.gastos.repository;

import ec.edu.uteq.gastos.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Las búsquedas traen el rol en la misma consulta, porque se usa fuera de la transacción. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByCorreo(String correo);

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findWithRolById(Long id);

    boolean existsByCorreo(String correo);

    @EntityGraph(attributePaths = "rol")
    List<Usuario> findByNombreContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByNombreAsc(
            String nombre, String correo);
}
