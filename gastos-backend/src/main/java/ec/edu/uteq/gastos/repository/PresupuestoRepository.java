package ec.edu.uteq.gastos.repository;

import ec.edu.uteq.gastos.entity.Presupuesto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    boolean existsByCategoriaId(Long categoriaId);

    List<Presupuesto> findByCategoriaIdAndUsuarioId(Long categoriaId, Long usuarioId);
}
