package ec.edu.uteq.gastos.service.impl;

import ec.edu.uteq.gastos.dto.request.CategoriaRequest;
import ec.edu.uteq.gastos.dto.response.CategoriaResponse;
import ec.edu.uteq.gastos.entity.Categoria;
import ec.edu.uteq.gastos.entity.NombreTipo;
import ec.edu.uteq.gastos.entity.Presupuesto;
import ec.edu.uteq.gastos.entity.TipoCategoria;
import ec.edu.uteq.gastos.exception.DatoDuplicadoException;
import ec.edu.uteq.gastos.exception.DatoInvalidoException;
import ec.edu.uteq.gastos.exception.OperacionNoPermitidaException;
import ec.edu.uteq.gastos.exception.RecursoNoEncontradoException;
import ec.edu.uteq.gastos.mapper.CategoriaMapper;
import ec.edu.uteq.gastos.repository.CategoriaRepository;
import ec.edu.uteq.gastos.repository.GastoRepository;
import ec.edu.uteq.gastos.repository.IngresoRepository;
import ec.edu.uteq.gastos.repository.PresupuestoRepository;
import ec.edu.uteq.gastos.repository.TipoCategoriaRepository;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import ec.edu.uteq.gastos.service.CategoriaService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    /** Al crear todavía no hay una categoría que excluir de la búsqueda de nombres repetidos. */
    private static final Long SIN_EXCLUIR = 0L;

    private final CategoriaRepository categoriaRepository;
    private final TipoCategoriaRepository tipoCategoriaRepository;
    private final IngresoRepository ingresoRepository;
    private final GastoRepository gastoRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaServiceImpl(
            CategoriaRepository categoriaRepository,
            TipoCategoriaRepository tipoCategoriaRepository,
            IngresoRepository ingresoRepository,
            GastoRepository gastoRepository,
            PresupuestoRepository presupuestoRepository,
            UsuarioRepository usuarioRepository,
            CategoriaMapper categoriaMapper) {
        this.categoriaRepository = categoriaRepository;
        this.tipoCategoriaRepository = tipoCategoriaRepository;
        this.ingresoRepository = ingresoRepository;
        this.gastoRepository = gastoRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaMapper = categoriaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(NombreTipo tipo, Long usuarioId) {
        List<NombreTipo> tipos = tipo == null ? List.of(NombreTipo.values()) : List.of(tipo);
        return convertir(categoriaRepository.findDisponibles(usuarioId, tipos));
    }

    @Override
    @Transactional
    public CategoriaResponse crear(CategoriaRequest request, Long usuarioId) {
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsNombreDisponible(nombre, request.tipo(), usuarioId, SIN_EXCLUIR)) {
            throw crearErrorNombreRepetido();
        }
        Categoria categoria = new Categoria(nombre, obtenerTipo(request.tipo()), request.color(), request.icono(),
                usuarioRepository.getReferenceById(usuarioId));
        return categoriaMapper.convertirAResponse(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaResponse editar(Long categoriaId, CategoriaRequest request, Long usuarioId) {
        Categoria categoria = obtenerPropia(categoriaId, usuarioId);
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsNombreDisponible(nombre, request.tipo(), usuarioId, categoriaId)) {
            throw crearErrorNombreRepetido();
        }
        return aplicarCambios(categoria, nombre, request);
    }

    @Override
    @Transactional
    public void eliminar(Long categoriaId, Long reemplazoId, Long usuarioId) {
        Categoria categoria = obtenerPropia(categoriaId, usuarioId);
        if (estaEnUso(categoriaId)) {
            if (reemplazoId == null) {
                throw new OperacionNoPermitidaException(
                        "La categoría tiene movimientos o presupuestos; elija una de reemplazo");
            }
            reasignar(categoria, obtenerReemplazo(categoria, reemplazoId, usuarioId), usuarioId);
        }
        categoriaRepository.delete(categoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarPredeterminadas() {
        return convertir(categoriaRepository.findPredeterminadas());
    }

    @Override
    @Transactional
    public CategoriaResponse crearPredeterminada(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsNombrePredeterminado(nombre, request.tipo(), SIN_EXCLUIR)) {
            throw crearErrorNombreRepetido();
        }
        Categoria categoria =
                new Categoria(nombre, obtenerTipo(request.tipo()), request.color(), request.icono(), null);
        return categoriaMapper.convertirAResponse(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaResponse editarPredeterminada(Long categoriaId, CategoriaRequest request) {
        Categoria categoria = obtenerPredeterminada(categoriaId);
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsNombrePredeterminado(nombre, request.tipo(), categoriaId)) {
            throw crearErrorNombreRepetido();
        }
        return aplicarCambios(categoria, nombre, request);
    }

    @Override
    @Transactional
    public CategoriaResponse cambiarEstadoPredeterminada(Long categoriaId, boolean activa) {
        Categoria categoria = obtenerPredeterminada(categoriaId);
        if (activa) {
            categoria.activar();
        } else {
            categoria.desactivar();
        }
        return categoriaMapper.convertirAResponse(categoria);
    }

    private CategoriaResponse aplicarCambios(Categoria categoria, String nombre, CategoriaRequest request) {
        // Un gasto no puede quedar asociado a una categoría de ingresos, ni al revés (RTF, P-09)
        if (categoria.getTipo().getNombre() != request.tipo() && estaEnUso(categoria.getId())) {
            throw new DatoInvalidoException("tipo",
                    "No puede cambiar el tipo: la categoría ya tiene movimientos o presupuestos");
        }
        categoria.editar(nombre, obtenerTipo(request.tipo()), request.color(), request.icono());
        return categoriaMapper.convertirAResponse(categoria);
    }

    // TODO(Jean Pierre): evaluar las alertas de los presupuestos que cambian, con AlertaService (módulo 14.6)
    private void reasignar(Categoria categoria, Categoria reemplazo, Long usuarioId) {
        ingresoRepository.reasignarCategoria(categoria.getId(), reemplazo, usuarioId);
        gastoRepository.reasignarCategoria(categoria.getId(), reemplazo, usuarioId);

        List<Presupuesto> presupuestosReemplazo =
                presupuestoRepository.findByCategoriaIdAndUsuarioId(reemplazo.getId(), usuarioId);
        for (Presupuesto presupuesto
                : presupuestoRepository.findByCategoriaIdAndUsuarioId(categoria.getId(), usuarioId)) {
            // Solo puede haber un presupuesto por categoría y mes: si el reemplazo ya tiene uno, se suman
            presupuestosReemplazo.stream().filter(presupuesto::esDelMismoMes).findFirst().ifPresentOrElse(
                    existente -> {
                        existente.sumarMonto(presupuesto.getMonto());
                        presupuestoRepository.delete(presupuesto);
                    },
                    () -> presupuesto.cambiarCategoria(reemplazo));
        }
    }

    private Categoria obtenerReemplazo(Categoria categoria, Long reemplazoId, Long usuarioId) {
        return categoriaRepository.findDisponiblePorId(reemplazoId, usuarioId)
                .filter(reemplazo -> !reemplazoId.equals(categoria.getId()))
                .filter(reemplazo -> reemplazo.getTipo().getNombre() == categoria.getTipo().getNombre())
                .orElseThrow(() -> new DatoInvalidoException("reemplazoId",
                        "Elija otra categoría del mismo tipo que esté activa"));
    }

    private boolean estaEnUso(Long categoriaId) {
        return ingresoRepository.existsByCategoriaId(categoriaId)
                || gastoRepository.existsByCategoriaId(categoriaId)
                || presupuestoRepository.existsByCategoriaId(categoriaId);
    }

    private Categoria obtenerPropia(Long categoriaId, Long usuarioId) {
        return categoriaRepository.findByIdAndUsuarioId(categoriaId, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
    }

    private Categoria obtenerPredeterminada(Long categoriaId) {
        return categoriaRepository.findByIdAndPredeterminadaTrue(categoriaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
    }

    private TipoCategoria obtenerTipo(NombreTipo nombre) {
        return tipoCategoriaRepository.findByNombre(nombre)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de categoría no encontrado"));
    }

    private DatoDuplicadoException crearErrorNombreRepetido() {
        return new DatoDuplicadoException("nombre", "Ya existe una categoría con ese nombre");
    }

    private List<CategoriaResponse> convertir(List<Categoria> categorias) {
        return categorias.stream().map(categoriaMapper::convertirAResponse).toList();
    }
}
