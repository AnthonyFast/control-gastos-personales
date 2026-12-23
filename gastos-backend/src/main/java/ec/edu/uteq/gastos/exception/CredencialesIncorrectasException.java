package ec.edu.uteq.gastos.exception;

/** RF-02: el mensaje es siempre el mismo, sin indicar qué dato falló (401). */
public class CredencialesIncorrectasException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CredencialesIncorrectasException() {
        super("Correo o contraseña incorrectos");
    }
}
