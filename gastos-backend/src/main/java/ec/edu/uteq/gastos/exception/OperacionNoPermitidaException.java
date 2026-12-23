package ec.edu.uteq.gastos.exception;

/** La operación contradice una regla de negocio, aunque los datos sean válidos (409). */
public class OperacionNoPermitidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
