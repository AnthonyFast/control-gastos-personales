package ec.edu.uteq.gastos.repository;

import ec.edu.uteq.gastos.entity.Categoria;
import ec.edu.uteq.gastos.entity.NombreTipo;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Una categoría está disponible para un usuario si es suya o si es predeterminada y está activa. */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    @Query("""
            SELECT c FROM Categoria c JOIN FETCH c.tipo t
             WHERE t.nombre IN :tipos
               AND (c.usuario.id = :usuarioId OR (c.predeterminada = TRUE AND c.activa = TRUE))
             ORDER BY t.id, LOWER(c.nombre)
            """)
    List<Categoria> findDisponibles(
            @Param("usuarioId") Long usuarioId, @Param("tipos") Collection<NombreTipo> tipos);

    @Query("""
            SELECT c FROM Categoria c JOIN FETCH c.tipo
             WHERE c.id = :id
               AND (c.usuario.id = :usuarioId OR (c.predeterminada = TRUE AND c.activa = TRUE))
            """)
    Optional<Categoria> findDisponiblePorId(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    @EntityGraph(attributePaths = "tipo")
    Optional<Categoria> findByIdAndUsuarioId(Long id, Long usuarioId);

    @EntityGraph(attributePaths = "tipo")
    Optional<Categoria> findByIdAndPredeterminadaTrue(Long id);

    @Query("""
            SELECT c FROM Categoria c JOIN FETCH c.tipo t
             WHERE c.predeterminada = TRUE
             ORDER BY t.id, LOWER(c.nombre)
            """)
    List<Categoria> findPredeterminadas();

    /** Busca el nombre, sin distinguir mayúsculas, entre las categorías disponibles para el usuario. */
    @Query("""
            SELECT COUNT(c) > 0 FROM Categoria c
             WHERE LOWER(c.nombre) = LOWER(:nombre) AND c.tipo.nombre = :tipo AND c.id <> :idExcluido
               AND (c.usuario.id = :usuarioId OR (c.predeterminada = TRUE AND c.activa = TRUE))
            """)
    boolean existsNombreDisponible(
            @Param("nombre") String nombre,
            @Param("tipo") NombreTipo tipo,
            @Param("usuarioId") Long usuarioId,
            @Param("idExcluido") Long idExcluido);

    @Query("""
            SELECT COUNT(c) > 0 FROM Categoria c
             WHERE LOWER(c.nombre) = LOWER(:nombre) AND c.tipo.nombre = :tipo AND c.id <> :idExcluido
               AND c.predeterminada = TRUE
            """)
    boolean existsNombrePredeterminado(
            @Param("nombre") String nombre,
            @Param("tipo") NombreTipo tipo,
            @Param("idExcluido") Long idExcluido);
}
