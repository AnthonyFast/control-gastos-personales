package ec.edu.uteq.gastos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tipo_categoria")
public class TipoCategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo")
    private Short id;

    @Enumerated(EnumType.STRING)
    @Column(name = "nombre", nullable = false, length = 10)
    private NombreTipo nombre;

    protected TipoCategoria() {
        // Requerido por JPA
    }

    public TipoCategoria(NombreTipo nombre) {
        this.nombre = nombre;
    }

    public Short getId() {
        return id;
    }

    public NombreTipo getNombre() {
        return nombre;
    }
}
