package ec.edu.uteq.gastos.repository;

import ec.edu.uteq.gastos.entity.Categoria;
import ec.edu.uteq.gastos.entity.Ingreso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IngresoRepository extends JpaRepository<Ingreso, Long> {

    boolean existsByCategoriaId(Long categoriaId);

    @Modifying
    @Query("""
            UPDATE Ingreso m SET m.categoria = :reemplazo
             WHERE m.categoria.id = :categoriaId AND m.usuario.id = :usuarioId
            """)
    int reasignarCategoria(
            @Param("categoriaId") Long categoriaId,
            @Param("reemplazo") Categoria reemplazo,
            @Param("usuarioId") Long usuarioId);
}
