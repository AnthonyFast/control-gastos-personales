package ec.edu.uteq.gastos.exception;

/** El registro no existe o pertenece a otro usuario (404). */
public class RecursoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
