package ec.edu.uteq.gastos.security;

import static ec.edu.uteq.gastos.DatosPrueba.INSTANTE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.config.AppConfig;
import ec.edu.uteq.gastos.config.JwtProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRETO = "clave-solo-para-pruebas-de-32-caracteres-o-mas";
    private static final Duration VIGENCIA = Duration.ofMinutes(60);

    @Test
    @DisplayName("RNF-08: el token sirve hasta un segundo antes de los 60 minutos")
    void obtenerUsuarioId_tokenVigente_devuelveId() {
        String token = crearServicio(SECRETO, INSTANTE).generarToken(DatosPrueba.crearUsuario(7L));

        Optional<Long> usuarioId = crearServicio(SECRETO, INSTANTE.plusSeconds(3599)).obtenerUsuarioId(token);

        assertEquals(Optional.of(7L), usuarioId);
    }

    @Test
    @DisplayName("RNF-08: el token vence pasados los 60 minutos")
    void obtenerUsuarioId_tokenVencido_devuelveVacio() {
        String token = crearServicio(SECRETO, INSTANTE).generarToken(DatosPrueba.crearUsuario(7L));

        Optional<Long> usuarioId = crearServicio(SECRETO, INSTANTE.plusSeconds(3601)).obtenerUsuarioId(token);

        assertEquals(Optional.empty(), usuarioId);
    }

    @Test
    @DisplayName("RF-04: rechaza un token firmado con otra clave")
    void obtenerUsuarioId_otraClave_devuelveVacio() {
        String token = crearServicio("otra-clave-distinta-de-32-caracteres-o-mas", INSTANTE)
                .generarToken(DatosPrueba.crearUsuario(7L));

        assertEquals(Optional.empty(), crearServicio(SECRETO, INSTANTE).obtenerUsuarioId(token));
    }

    @Test
    @DisplayName("RF-04: rechaza un texto que no es un token")
    void obtenerUsuarioId_textoCualquiera_devuelveVacio() {
        assertEquals(Optional.empty(), crearServicio(SECRETO, INSTANTE).obtenerUsuarioId("no-es-un-token"));
    }

    @Test
    @DisplayName("RNF-08: no acepta una clave secreta de menos de 256 bits")
    void constructor_claveCorta_lanzaExcepcion() {
        assertThrows(RuntimeException.class, () -> crearServicio("corta", INSTANTE));
    }

    private JwtService crearServicio(String secreto, Instant instante) {
        return new JwtService(new JwtProperties(secreto, VIGENCIA), Clock.fixed(instante, AppConfig.ZONA_HORARIA));
    }
}
