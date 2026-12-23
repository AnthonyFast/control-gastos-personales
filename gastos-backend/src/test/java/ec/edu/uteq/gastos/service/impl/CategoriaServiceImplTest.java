package ec.edu.uteq.gastos.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.dto.request.CategoriaRequest;
import ec.edu.uteq.gastos.dto.response.CategoriaResponse;
import ec.edu.uteq.gastos.entity.Categoria;
import ec.edu.uteq.gastos.entity.NombreTipo;
import ec.edu.uteq.gastos.entity.Presupuesto;
import ec.edu.uteq.gastos.entity.TipoCategoria;
import ec.edu.uteq.gastos.entity.Usuario;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CategoriaServiceImplTest {

    private static final Long USUARIO_ID = 2L;
    private static final Long GIMNASIO_ID = 13L;
    private static final Long ALIMENTACION_ID = 5L;
    private static final CategoriaRequest GASTO =
            new CategoriaRequest(" Mascotas ", NombreTipo.GASTO, "#8D6E63", "pets");
    private static final CategoriaRequest INGRESO =
            new CategoriaRequest("Mascotas", NombreTipo.INGRESO, "#8D6E63", "pets");

    private final Usuario usuario = DatosPrueba.crearUsuario(USUARIO_ID);
    private final Categoria gimnasio =
            DatosPrueba.crearCategoria(GIMNASIO_ID, "Gimnasio", NombreTipo.GASTO, usuario);
    private final Categoria alimentacion =
            DatosPrueba.crearCategoria(ALIMENTACION_ID, "Alimentación", NombreTipo.GASTO, null);

    private CategoriaRepository categoriaRepository;
    private IngresoRepository ingresoRepository;
    private GastoRepository gastoRepository;
    private PresupuestoRepository presupuestoRepository;
    private CategoriaServiceImpl categoriaService;

    @BeforeEach
    void preparar() {
        categoriaRepository = mock(CategoriaRepository.class);
        ingresoRepository = mock(IngresoRepository.class);
        gastoRepository = mock(GastoRepository.class);
        presupuestoRepository = mock(PresupuestoRepository.class);
        TipoCategoriaRepository tipoCategoriaRepository = mock(TipoCategoriaRepository.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        for (NombreTipo tipo : NombreTipo.values()) {
            when(tipoCategoriaRepository.findByNombre(tipo)).thenReturn(Optional.of(new TipoCategoria(tipo)));
        }
        when(usuarioRepository.getReferenceById(USUARIO_ID)).thenReturn(usuario);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(llamada -> llamada.getArgument(0));
        when(categoriaRepository.findByIdAndUsuarioId(GIMNASIO_ID, USUARIO_ID)).thenReturn(Optional.of(gimnasio));
        when(categoriaRepository.findByIdAndPredeterminadaTrue(ALIMENTACION_ID))
                .thenReturn(Optional.of(alimentacion));
        categoriaService = new CategoriaServiceImpl(categoriaRepository, tipoCategoriaRepository, ingresoRepository,
                gastoRepository, presupuestoRepository, usuarioRepository, new CategoriaMapper());
    }

    @Test
    @DisplayName("RF-09: sin tipo lista ingresos y gastos; con tipo, solo ese")
    void listar_conYSinTipo_filtra() {
        when(categoriaRepository.findDisponibles(USUARIO_ID, List.of(NombreTipo.INGRESO, NombreTipo.GASTO)))
                .thenReturn(List.of(alimentacion, gimnasio));
        when(categoriaRepository.findDisponibles(USUARIO_ID, List.of(NombreTipo.GASTO)))
                .thenReturn(List.of(gimnasio));

        assertEquals(2, categoriaService.listar(null, USUARIO_ID).size());
        assertEquals("Gimnasio", categoriaService.listar(NombreTipo.GASTO, USUARIO_ID).get(0).nombre());
    }

    @Test
    @DisplayName("RF-07: crea la categoría del usuario, sin espacios sobrantes en el nombre")
    void crear_datosValidos_guardaCategoriaPropia() {
        CategoriaResponse respuesta = categoriaService.crear(GASTO, USUARIO_ID);

        ArgumentCaptor<Categoria> guardada = ArgumentCaptor.forClass(Categoria.class);
        verify(categoriaRepository).save(guardada.capture());
        assertSame(usuario, guardada.getValue().getUsuario());
        assertEquals("Mascotas", respuesta.nombre());
        assertFalse(respuesta.predeterminada());
        assertTrue(respuesta.activa());
    }

    @Test
    @DisplayName("RF-07: no repite el nombre entre las categorías disponibles del mismo tipo")
    void crear_nombreRepetido_lanzaExcepcion() {
        when(categoriaRepository.existsNombreDisponible("Mascotas", NombreTipo.GASTO, USUARIO_ID, 0L))
                .thenReturn(true);

        DatoDuplicadoException excepcion =
                assertThrows(DatoDuplicadoException.class, () -> categoriaService.crear(GASTO, USUARIO_ID));

        assertEquals("nombre", excepcion.getCampo());
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("RF-08: edita una categoría propia, incluso su tipo si no está en uso")
    void editar_sinUso_aplicaCambios() {
        CategoriaResponse respuesta = categoriaService.editar(GIMNASIO_ID, INGRESO, USUARIO_ID);

        assertEquals(new CategoriaResponse(
                GIMNASIO_ID, "Mascotas", NombreTipo.INGRESO, "#8D6E63", "pets", false, true), respuesta);
    }

    @Test
    @DisplayName("P-09: no cambia el tipo de una categoría con movimientos, pero sí sus otros datos")
    void editar_tipoConMovimientos_lanzaExcepcion() {
        when(gastoRepository.existsByCategoriaId(GIMNASIO_ID)).thenReturn(true);

        DatoInvalidoException excepcion = assertThrows(DatoInvalidoException.class,
                () -> categoriaService.editar(GIMNASIO_ID, INGRESO, USUARIO_ID));

        assertEquals("tipo", excepcion.getCampo());
        assertEquals("Gimnasio", gimnasio.getNombre());
        assertEquals("Mascotas", categoriaService.editar(GIMNASIO_ID, GASTO, USUARIO_ID).nombre());
    }

    @Test
    @DisplayName("RF-08 y RNF-06: no edita ni elimina una categoría predeterminada o de otro usuario")
    void editarYEliminar_categoriaAjena_lanzaExcepcion() {
        when(categoriaRepository.findByIdAndUsuarioId(ALIMENTACION_ID, USUARIO_ID)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> categoriaService.editar(ALIMENTACION_ID, GASTO, USUARIO_ID));
        assertThrows(RecursoNoEncontradoException.class,
                () -> categoriaService.eliminar(ALIMENTACION_ID, null, USUARIO_ID));
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    @DisplayName("RF-08: una categoría sin uso se elimina directamente")
    void eliminar_sinUso_elimina() {
        categoriaService.eliminar(GIMNASIO_ID, null, USUARIO_ID);

        verify(categoriaRepository).delete(gimnasio);
        verify(gastoRepository, never()).reasignarCategoria(any(), any(), any());
    }

    @Test
    @DisplayName("RF-08: una categoría en uso exige una de reemplazo")
    void eliminar_enUsoSinReemplazo_lanzaExcepcion() {
        when(presupuestoRepository.existsByCategoriaId(GIMNASIO_ID)).thenReturn(true);

        assertThrows(OperacionNoPermitidaException.class,
                () -> categoriaService.eliminar(GIMNASIO_ID, null, USUARIO_ID));

        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    @DisplayName("RF-08: pasa los movimientos y presupuestos al reemplazo y suma los del mismo mes")
    void eliminar_conReemplazo_reasignaYSumaPresupuestos() {
        // Preparar
        Presupuesto gimnasioNoviembre = new Presupuesto(usuario, gimnasio, 11, 2026, new BigDecimal("30.00"));
        Presupuesto gimnasioDiciembre = new Presupuesto(usuario, gimnasio, 12, 2026, new BigDecimal("30.00"));
        Presupuesto alimentacionDiciembre =
                new Presupuesto(usuario, alimentacion, 12, 2026, new BigDecimal("130.00"));
        when(gastoRepository.existsByCategoriaId(GIMNASIO_ID)).thenReturn(true);
        when(categoriaRepository.findDisponiblePorId(ALIMENTACION_ID, USUARIO_ID))
                .thenReturn(Optional.of(alimentacion));
        when(presupuestoRepository.findByCategoriaIdAndUsuarioId(GIMNASIO_ID, USUARIO_ID))
                .thenReturn(List.of(gimnasioNoviembre, gimnasioDiciembre));
        when(presupuestoRepository.findByCategoriaIdAndUsuarioId(ALIMENTACION_ID, USUARIO_ID))
                .thenReturn(List.of(alimentacionDiciembre));

        // Ejecutar
        categoriaService.eliminar(GIMNASIO_ID, ALIMENTACION_ID, USUARIO_ID);

        // Verificar
        verify(ingresoRepository).reasignarCategoria(GIMNASIO_ID, alimentacion, USUARIO_ID);
        verify(gastoRepository).reasignarCategoria(GIMNASIO_ID, alimentacion, USUARIO_ID);
        assertSame(alimentacion, gimnasioNoviembre.getCategoria());
        assertEquals(new BigDecimal("160.00"), alimentacionDiciembre.getMonto());
        verify(presupuestoRepository).delete(gimnasioDiciembre);
        verify(presupuestoRepository, never()).delete(gimnasioNoviembre);
        verify(categoriaRepository).delete(gimnasio);
    }

    @Test
    @DisplayName("RF-08: el reemplazo debe ser otra categoría, disponible y del mismo tipo")
    void eliminar_reemplazoInvalido_lanzaExcepcion() {
        Categoria sueldo = DatosPrueba.crearCategoria(1L, "Sueldo", NombreTipo.INGRESO, null);
        when(gastoRepository.existsByCategoriaId(GIMNASIO_ID)).thenReturn(true);
        when(categoriaRepository.findDisponiblePorId(1L, USUARIO_ID)).thenReturn(Optional.of(sueldo));
        when(categoriaRepository.findDisponiblePorId(GIMNASIO_ID, USUARIO_ID)).thenReturn(Optional.of(gimnasio));
        when(categoriaRepository.findDisponiblePorId(99L, USUARIO_ID)).thenReturn(Optional.empty());

        for (Long reemplazoId : List.of(1L, GIMNASIO_ID, 99L)) {
            assertThrows(DatoInvalidoException.class,
                    () -> categoriaService.eliminar(GIMNASIO_ID, reemplazoId, USUARIO_ID));
        }
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    @DisplayName("RF-06: crea una categoría predeterminada, que no pertenece a ningún usuario")
    void crearPredeterminada_datosValidos_guardaSinUsuario() {
        assertTrue(categoriaService.crearPredeterminada(GASTO).predeterminada());

        ArgumentCaptor<Categoria> guardada = ArgumentCaptor.forClass(Categoria.class);
        verify(categoriaRepository).save(guardada.capture());
        assertNull(guardada.getValue().getUsuario());
    }

    @Test
    @DisplayName("RF-06: las predeterminadas tampoco repiten el nombre")
    void predeterminadas_nombreRepetido_lanzaExcepcion() {
        when(categoriaRepository.existsNombrePredeterminado("Mascotas", NombreTipo.GASTO, 0L)).thenReturn(true);
        when(categoriaRepository.existsNombrePredeterminado("Mascotas", NombreTipo.GASTO, ALIMENTACION_ID))
                .thenReturn(true);

        assertThrows(DatoDuplicadoException.class, () -> categoriaService.crearPredeterminada(GASTO));
        assertThrows(DatoDuplicadoException.class,
                () -> categoriaService.editarPredeterminada(ALIMENTACION_ID, GASTO));
    }

    @Test
    @DisplayName("RF-06: lista, edita, desactiva y activa las predeterminadas")
    void predeterminadas_editarYCambiarEstado_aplicaCambios() {
        when(categoriaRepository.findPredeterminadas()).thenReturn(List.of(alimentacion));

        assertEquals(1, categoriaService.listarPredeterminadas().size());
        assertEquals("Mascotas", categoriaService.editarPredeterminada(ALIMENTACION_ID, GASTO).nombre());
        assertFalse(categoriaService.cambiarEstadoPredeterminada(ALIMENTACION_ID, false).activa());
        assertTrue(categoriaService.cambiarEstadoPredeterminada(ALIMENTACION_ID, true).activa());
    }

    @Test
    @DisplayName("RF-06: no edita como predeterminada una categoría que no lo es")
    void editarPredeterminada_categoriaPropia_lanzaExcepcion() {
        when(categoriaRepository.findByIdAndPredeterminadaTrue(GIMNASIO_ID)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> categoriaService.editarPredeterminada(GIMNASIO_ID, GASTO));
    }
}
