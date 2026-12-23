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
import java.math.BigDecimal;

/** Monto máximo de gasto de una categoría en un mes. El módulo 14.5 agrega su gestión. */
@Entity
@Table(name = "presupuesto")
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_presupuesto")
    private Long id;

    @Column(name = "mes", nullable = false)
    private short mes;

    @Column(name = "anio", nullable = false)
    private short anio;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    protected Presupuesto() {
        // Requerido por JPA
    }

    public Presupuesto(Usuario usuario, Categoria categoria, int mes, int anio, BigDecimal monto) {
        this.usuario = usuario;
        this.categoria = categoria;
        this.mes = (short) mes;
        this.anio = (short) anio;
        this.monto = monto;
    }

    public void cambiarCategoria(Categoria nuevaCategoria) {
        this.categoria = nuevaCategoria;
    }

    public void sumarMonto(BigDecimal montoAdicional) {
        this.monto = monto.add(montoAdicional);
    }

    public boolean esDelMismoMes(Presupuesto otro) {
        return mes == otro.mes && anio == otro.anio;
    }

    public Long getId() {
        return id;
    }

    public short getMes() {
        return mes;
    }

    public short getAnio() {
        return anio;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
