package ec.edu.uteq.gastos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** El módulo 14.3 agrega su registro y edición. */
@Entity
@Table(name = "ingreso")
public class Ingreso extends Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ingreso")
    private Long id;

    protected Ingreso() {
        // Requerido por JPA
    }

    public Long getId() {
        return id;
    }
}
