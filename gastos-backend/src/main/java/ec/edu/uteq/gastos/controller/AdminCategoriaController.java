package ec.edu.uteq.gastos.controller;

import ec.edu.uteq.gastos.dto.request.CategoriaRequest;
import ec.edu.uteq.gastos.dto.request.EstadoRequest;
import ec.edu.uteq.gastos.dto.response.CategoriaResponse;
import ec.edu.uteq.gastos.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Administración de categorías predeterminadas")
@RestController
@RequestMapping("/api/v1/admin/categorias")
public class AdminCategoriaController {

    private final CategoriaService categoriaService;

    public AdminCategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @Operation(summary = "Listar las categorías predeterminadas (RF-06)")
    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(categoriaService.listarPredeterminadas());
    }

    @Operation(summary = "Crear una categoría predeterminada (RF-06)")
    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crearPredeterminada(request));
    }

    @Operation(summary = "Editar una categoría predeterminada (RF-06)")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponse> editar(
            @PathVariable("id") Long id, @Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.ok(categoriaService.editarPredeterminada(id, request));
    }

    @Operation(summary = "Activar o desactivar una categoría predeterminada (RF-06)")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<CategoriaResponse> cambiarEstado(
            @PathVariable("id") Long id, @Valid @RequestBody EstadoRequest request) {
        return ResponseEntity.ok(categoriaService.cambiarEstadoPredeterminada(id, request.activo()));
    }
}
