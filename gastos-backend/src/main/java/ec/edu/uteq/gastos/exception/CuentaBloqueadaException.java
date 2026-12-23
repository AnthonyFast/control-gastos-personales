package ec.edu.uteq.gastos.exception;

/** RF-02: la cuenta está bloqueada por 5 intentos fallidos consecutivos (423). */
public class CuentaBloqueadaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CuentaBloqueadaException() {
        super("Cuenta bloqueada temporalmente; intente en 15 minutos");
    }
}
