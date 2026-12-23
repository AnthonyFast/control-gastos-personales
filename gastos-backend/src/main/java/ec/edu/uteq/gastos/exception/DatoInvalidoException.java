package ec.edu.uteq.gastos.exception;

/** Un dato no cumple una regla que las anotaciones del DTO no pueden comprobar (400). */
public class DatoInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String campo;

    public DatoInvalidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
