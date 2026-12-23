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
@Table(name = "rol")
public class Rol {

    // SMALLINT en la base de datos: con Integer, Hibernate rechazaría el esquema (RTF, P-11)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Short id;

    @Enumerated(EnumType.STRING)
    @Column(name = "nombre", nullable = false, length = 20)
    private NombreRol nombre;

    protected Rol() {
        // Requerido por JPA
    }

    public Rol(NombreRol nombre) {
        this.nombre = nombre;
    }

    public Short getId() {
        return id;
    }

    public NombreRol getNombre() {
        return nombre;
    }
}
