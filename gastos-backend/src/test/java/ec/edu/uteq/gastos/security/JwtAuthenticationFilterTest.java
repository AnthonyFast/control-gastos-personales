package ec.edu.uteq.gastos.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.uteq.gastos.DatosPrueba;
import ec.edu.uteq.gastos.entity.Usuario;
import ec.edu.uteq.gastos.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private UsuarioRepository usuarioRepository;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private FilterChain filterChain;
    private JwtAuthenticationFilter filtro;

    @BeforeEach
    void preparar() {
        SecurityContextHolder.clearContext();
        jwtService = mock(JwtService.class);
        usuarioRepository = mock(UsuarioRepository.class);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        filterChain = mock(FilterChain.class);
        filtro = new JwtAuthenticationFilter(jwtService, new UsuarioDetailsService(usuarioRepository));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("RF-04: un token válido identifica al usuario y su rol")
    void doFilterInternal_tokenValido_autentica() throws Exception {
        prepararToken(DatosPrueba.crearUsuario(7L));

        filtro.doFilterInternal(request, response, filterChain);

        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        assertEquals(7L, ((UsuarioAutenticado) autenticacion.getPrincipal()).getId());
        assertEquals("ROLE_USUARIO", autenticacion.getAuthorities().iterator().next().getAuthority());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("DA-09: el token de un usuario desactivado deja de servir de inmediato")
    void doFilterInternal_usuarioDesactivado_noAutentica() throws Exception {
        Usuario usuario = DatosPrueba.crearUsuario(7L);
        usuario.desactivar();
        prepararToken(usuario);

        filtro.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("RF-04: sin token la petición continúa como anónima")
    void doFilterInternal_sinToken_noAutentica() throws Exception {
        filtro.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    private void prepararToken(Usuario usuario) {
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        when(jwtService.obtenerUsuarioId("token")).thenReturn(Optional.of(usuario.getId()));
        when(usuarioRepository.findWithRolById(usuario.getId())).thenReturn(Optional.of(usuario));
    }
}
