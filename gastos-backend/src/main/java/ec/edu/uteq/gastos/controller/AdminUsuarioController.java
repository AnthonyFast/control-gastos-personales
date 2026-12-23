package ec.edu.uteq.gastos.controller;

import ec.edu.uteq.gastos.dto.request.EstadoRequest;
import ec.edu.uteq.gastos.dto.response.UsuarioResponse;
import ec.edu.uteq.gastos.security.UsuarioAutenticado;
import ec.edu.uteq.gastos.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Administración de usuarios")
@RestController
@RequestMapping("/api/v1/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    public AdminUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Listar y buscar usuarios por nombre o correo (RF-05)")
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar(
            @RequestParam(name = "buscar", required = false) String buscar) {
        return ResponseEntity.ok(usuarioService.listar(buscar));
    }

    @Operation(summary = "Activar o desactivar un usuario (RF-05)")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse> cambiarEstado(
            @PathVariable("id") Long id,
            @Valid @RequestBody EstadoRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado administrador) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, request.activo(), administrador.getId()));
    }
}
