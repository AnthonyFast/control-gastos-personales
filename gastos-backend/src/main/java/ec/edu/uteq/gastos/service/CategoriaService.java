package ec.edu.uteq.gastos.service;

import ec.edu.uteq.gastos.dto.request.CategoriaRequest;
import ec.edu.uteq.gastos.dto.response.CategoriaResponse;
import ec.edu.uteq.gastos.entity.NombreTipo;
import java.util.List;

public interface CategoriaService {

    /**
     * Lista las categorías del usuario y las predeterminadas activas. Sin tipo, incluye ingresos y gastos.
     * Requisito: RF-09.
     */
    List<CategoriaResponse> listar(NombreTipo tipo, Long usuarioId);

    /**
     * Crea una categoría propia. El nombre no se repite dentro del mismo tipo.
     * Requisito: RF-07.
     */
    CategoriaResponse crear(CategoriaRequest request, Long usuarioId);

    /**
     * Edita una categoría propia. El tipo no cambia si ya tiene movimientos o presupuestos.
     * Requisito: RF-08.
     */
    CategoriaResponse editar(Long categoriaId, CategoriaRequest request, Long usuarioId);

    /**
     * Elimina una categoría propia. Si está en uso, exige una de reemplazo y le pasa sus movimientos y presupuestos.
     * Requisitos: RF-08 y RNF-10.
     */
    void eliminar(Long categoriaId, Long reemplazoId, Long usuarioId);

    /**
     * Lista las categorías predeterminadas, también las desactivadas.
     * Requisito: RF-06.
     */
    List<CategoriaResponse> listarPredeterminadas();

    /**
     * Crea una categoría que verán todos los usuarios.
     * Requisito: RF-06.
     */
    CategoriaResponse crearPredeterminada(CategoriaRequest request);

    /**
     * Edita una categoría predeterminada. El cambio lo ven todos los usuarios (DA-04).
     * Requisito: RF-06.
     */
    CategoriaResponse editarPredeterminada(Long categoriaId, CategoriaRequest request);

    /**
     * Activa o desactiva una categoría predeterminada. Los movimientos que ya la usan se conservan.
     * Requisito: RF-06.
     */
    CategoriaResponse cambiarEstadoPredeterminada(Long categoriaId, boolean activa);
}
