package ec.edu.uteq.gastos.repository;

import ec.edu.uteq.gastos.entity.NombreRol;
import ec.edu.uteq.gastos.entity.Rol;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Short> {

    Optional<Rol> findByNombre(NombreRol nombre);
}
