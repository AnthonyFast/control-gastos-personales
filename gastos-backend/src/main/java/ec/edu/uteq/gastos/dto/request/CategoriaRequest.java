package ec.edu.uteq.gastos.dto.request;

import ec.edu.uteq.gastos.entity.NombreTipo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** RF-06 y RF-07: datos de una categoría. */
public record CategoriaRequest(
        @NotBlank(message = "Ingrese el nombre de la categoría")
        @Size(max = 40, message = "El nombre puede tener hasta 40 caracteres")
        String nombre,

        @NotNull(message = "Elija si es de ingresos o de gastos")
        NombreTipo tipo,

        @NotNull(message = "Elija un color")
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Elija un color válido")
        String color,

        @NotNull(message = "Elija un ícono")
        @Pattern(regexp = "^[a-z0-9_]{1,40}$", message = "Elija un ícono válido")
        String icono) {
}
