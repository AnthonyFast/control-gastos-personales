package ec.edu.uteq.gastos.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RegistroRequestTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void abrir() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void cerrar() {
        fabrica.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcdefg1", "Prueba123*", "contraseña1"})
    @DisplayName("RF-01: acepta contraseñas de 8 o más caracteres con letras y números")
    void validar_contrasenaValida_sinErrores(String contrasena) {
        assertEquals(Set.of(), validar("María León", "maria@ejemplo.com", contrasena));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abcdef1", "abcdefgh", "12345678"})
    @DisplayName("RF-01: rechaza contraseñas cortas, sin números o sin letras")
    void validar_contrasenaInvalida_marcaElCampo(String contrasena) {
        assertEquals(Set.of("contrasena"), validar("María León", "maria@ejemplo.com", contrasena));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "maria", "maria@", "maria@ejemplo", "maria leon@ejemplo.com"})
    @DisplayName("RF-01: rechaza correos con formato inválido")
    void validar_correoInvalido_marcaElCampo(String correo) {
        assertEquals(Set.of("correo"), validar("María León", correo, "Prueba123"));
    }

    @Test
    @DisplayName("RF-01: el nombre es obligatorio y tiene un máximo de 100 caracteres")
    void validar_nombreInvalido_marcaElCampo() {
        assertEquals(Set.of("nombre"), validar("  ", "maria@ejemplo.com", "Prueba123"));
        assertEquals(Set.of("nombre"), validar("a".repeat(101), "maria@ejemplo.com", "Prueba123"));
        assertEquals(Set.of(), validar("a".repeat(100), "maria@ejemplo.com", "Prueba123"));
    }

    private Set<String> validar(String nombre, String correo, String contrasena) {
        return validador.validate(new RegistroRequest(nombre, correo, contrasena, contrasena)).stream()
                .map(error -> error.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
