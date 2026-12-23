package ec.edu.uteq.gastos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** El módulo 14.4 agrega su registro y edición. */
@Entity
@Table(name = "gasto")
public class Gasto extends Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_gasto")
    private Long id;

    protected Gasto() {
        // Requerido por JPA
    }

    public Long getId() {
        return id;
    }
}
