package ec.edu.uteq.gastos.entity;

import static ec.edu.uteq.gastos.DatosPrueba.AHORA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.uteq.gastos.DatosPrueba;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UsuarioTest {

    private Usuario usuario;

    @BeforeEach
    void preparar() {
        usuario = DatosPrueba.crearUsuario(1L);
    }

    @Test
    @DisplayName("RF-02: cuatro intentos fallidos no bloquean la cuenta")
    void registrarIntentoFallido_cuatroIntentos_noBloquea() {
        fallar(4);

        assertEquals(4, usuario.getIntentosFallidos());
        assertFalse(usuario.estaBloqueado(AHORA));
    }

    @Test
    @DisplayName("RF-02: el quinto intento fallido bloquea la cuenta 15 minutos")
    void registrarIntentoFallido_quintoIntento_bloqueaQuinceMinutos() {
        fallar(5);

        LocalDateTime fin = AHORA.plusMinutes(15);
        assertEquals(fin, usuario.getBloqueadoHasta());
        assertTrue(usuario.estaBloqueado(fin.minusSeconds(1)));
        assertFalse(usuario.estaBloqueado(fin));
    }

    @Test
    @DisplayName("RF-02 y P-04: fallar con el bloqueo vencido empieza la cuenta en 1, no en 6")
    void registrarIntentoFallido_bloqueoVencido_empiezaDeCero() {
        fallar(5);

        usuario.registrarIntentoFallido(AHORA.plusMinutes(16));

        assertEquals(1, usuario.getIntentosFallidos());
        assertNull(usuario.getBloqueadoHasta());
    }

    @Test
    @DisplayName("RF-05: una cuenta se puede desactivar y volver a activar")
    void desactivar_yActivar_cambiaElEstado() {
        usuario.desactivar();
        assertFalse(usuario.isActivo());

        usuario.activar();
        assertTrue(usuario.isActivo());
    }

    private void fallar(int veces) {
        for (int intento = 0; intento < veces; intento++) {
            usuario.registrarIntentoFallido(AHORA);
        }
    }
}
