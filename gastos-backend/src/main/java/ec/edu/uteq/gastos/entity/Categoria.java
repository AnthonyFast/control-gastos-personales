package ec.edu.uteq.gastos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Categoría predeterminada (sin usuario) o propia de un usuario. */
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo", nullable = false)
    private TipoCategoria tipo;

    // CHAR(7) en la base de datos: sin esta anotación, Hibernate esperaría VARCHAR (RTF, P-11)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "color", length = 7)
    private String color;

    @Column(name = "icono", length = 40)
    private String icono;

    @Column(name = "predeterminada", nullable = false)
    private boolean predeterminada;

    @Column(name = "activa", nullable = false)
    private boolean activa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    protected Categoria() {
        // Requerido por JPA
    }

    /** Si no se indica un usuario, la categoría es predeterminada y la ven todos. */
    public Categoria(String nombre, TipoCategoria tipo, String color, String icono, Usuario usuario) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.color = color;
        this.icono = icono;
        this.usuario = usuario;
        this.predeterminada = usuario == null;
        this.activa = true;
    }

    public void editar(String nuevoNombre, TipoCategoria nuevoTipo, String nuevoColor, String nuevoIcono) {
        this.nombre = nuevoNombre;
        this.tipo = nuevoTipo;
        this.color = nuevoColor;
        this.icono = nuevoIcono;
    }

    public void activar() {
        activa = true;
    }

    public void desactivar() {
        activa = false;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoCategoria getTipo() {
        return tipo;
    }

    public String getColor() {
        return color;
    }

    public String getIcono() {
        return icono;
    }

    public boolean isPredeterminada() {
        return predeterminada;
    }

    public boolean isActiva() {
        return activa;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
