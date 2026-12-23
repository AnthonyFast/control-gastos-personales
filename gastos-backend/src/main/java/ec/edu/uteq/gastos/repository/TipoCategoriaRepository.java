package ec.edu.uteq.gastos.repository;

import ec.edu.uteq.gastos.entity.NombreTipo;
import ec.edu.uteq.gastos.entity.TipoCategoria;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoCategoriaRepository extends JpaRepository<TipoCategoria, Short> {

    Optional<TipoCategoria> findByNombre(NombreTipo nombre);
}
