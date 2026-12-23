package ec.edu.uteq.gastos.service;

import ec.edu.uteq.gastos.dto.response.UsuarioResponse;
import java.util.List;

public interface UsuarioService {

    /**
     * Lista los usuarios cuyo nombre o correo contiene el texto. Sin texto, los lista todos.
     * Requisito: RF-05.
     */
    List<UsuarioResponse> listar(String buscar);

    /**
     * Activa o desactiva una cuenta. Sus datos se conservan.
     * Requisito: RF-05.
     */
    UsuarioResponse cambiarEstado(Long usuarioId, boolean activo, Long administradorId);

    /**
     * Crea el administrador inicial si su correo todavía no está registrado.
     * Decisión DA-02.
     *
     * @return true si lo creó
     */
    boolean crearAdministradorInicial(String correo, String contrasena);
}
