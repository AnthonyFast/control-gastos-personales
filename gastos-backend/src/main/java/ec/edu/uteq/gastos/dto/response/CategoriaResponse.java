package ec.edu.uteq.gastos.dto.response;

import ec.edu.uteq.gastos.entity.NombreTipo;

/** Las predeterminadas no puede editarlas ni eliminarlas el usuario (RF-08). */
public record CategoriaResponse(
        Long id,
        String nombre,
        NombreTipo tipo,
        String color,
        String icono,
        boolean predeterminada,
        boolean activa) {
}
