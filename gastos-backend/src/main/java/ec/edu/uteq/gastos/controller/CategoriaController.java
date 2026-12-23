package ec.edu.uteq.gastos.controller;

import ec.edu.uteq.gastos.dto.request.CategoriaRequest;
import ec.edu.uteq.gastos.dto.response.CategoriaResponse;
import ec.edu.uteq.gastos.entity.NombreTipo;
import ec.edu.uteq.gastos.security.UsuarioAutenticado;
import ec.edu.uteq.gastos.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Categorías")
@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @Operation(summary = "Listar las categorías propias y las predeterminadas activas (RF-09)")
    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar(
            @RequestParam(name = "tipo", required = false) NombreTipo tipo,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(categoriaService.listar(tipo, usuario.getId()));
    }

    @Operation(summary = "Crear una categoría propia (RF-07)")
    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(
            @Valid @RequestBody CategoriaRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(request, usuario.getId()));
    }

    @Operation(summary = "Editar una categoría propia (RF-08)")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponse> editar(
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoriaRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(categoriaService.editar(id, request, usuario.getId()));
    }

    @Operation(summary = "Eliminar una categoría propia, con reemplazo si está en uso (RF-08)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable("id") Long id,
            @RequestParam(name = "reemplazoId", required = false) Long reemplazoId,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        categoriaService.eliminar(id, reemplazoId, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
