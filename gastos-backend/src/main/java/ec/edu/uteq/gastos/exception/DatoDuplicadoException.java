package ec.edu.uteq.gastos.exception;

/** El dato ya está registrado y debe ser único (409). */
public class DatoDuplicadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String campo;

    public DatoDuplicadoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
