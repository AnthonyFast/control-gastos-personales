package ec.edu.uteq.gastos.mapper;

import ec.edu.uteq.gastos.dto.response.CategoriaResponse;
import ec.edu.uteq.gastos.entity.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public CategoriaResponse convertirAResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getTipo().getNombre(),
                categoria.getColor(),
                categoria.getIcono(),
                categoria.isPredeterminada(),
                categoria.isActiva());
    }
}
