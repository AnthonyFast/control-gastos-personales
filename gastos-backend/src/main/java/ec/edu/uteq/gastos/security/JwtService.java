package ec.edu.uteq.gastos.security;

import ec.edu.uteq.gastos.config.JwtProperties;
import ec.edu.uteq.gastos.entity.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** RNF-08: genera y valida los tokens de sesión, firmados con HS256. */
@Service
public class JwtService {

    private static final Logger LOG = LoggerFactory.getLogger(JwtService.class);

    private final SecretKey clave;
    private final JwtProperties jwtProperties;
    private final Clock reloj;

    public JwtService(JwtProperties jwtProperties, Clock reloj) {
        // Rechaza las claves de menos de 256 bits, con lo que la aplicación no arranca con una clave débil
        this.clave = Keys.hmacShaKeyFor(jwtProperties.secreto().getBytes(StandardCharsets.UTF_8));
        this.jwtProperties = jwtProperties;
        this.reloj = reloj;
    }

    /** Genera un token con el id, el correo y el rol del usuario. */
    public String generarToken(Usuario usuario) {
        Instant ahora = reloj.instant();
        return Jwts.builder()
                .subject(usuario.getId().toString())
                .claim("correo", usuario.getCorreo())
                .claim("rol", usuario.getRol().getNombre().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(jwtProperties.vigencia())))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    /** Devuelve el id del usuario si el token es auténtico y no ha vencido. */
    public Optional<Long> obtenerUsuarioId(String token) {
        try {
            String usuarioId = Jwts.parser()
                    .verifyWith(clave)
                    .clock(() -> Date.from(reloj.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Optional.of(Long.valueOf(usuarioId));
        } catch (JwtException | IllegalArgumentException excepcion) {
            LOG.debug("Token rechazado: {}", excepcion.getClass().getSimpleName());
            return Optional.empty();
        }
    }
}
