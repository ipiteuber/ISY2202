package com.duoc.gamerzone.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    private final JwtService jwtService = mock(JwtService.class);
    private final UserDetailsService usuarios = mock(UserDetailsService.class);
    private final JwtAuthenticationFilter filtro = new JwtAuthenticationFilter(jwtService, usuarios);

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private MockFilterChain ejecutar(String header) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/perfil");
        if (header != null) {
            req.addHeader("Authorization", header);
        }
        MockFilterChain cadena = new MockFilterChain();
        filtro.doFilter(req, new MockHttpServletResponse(), cadena);
        return cadena;
    }

    private void tokenValidoPara(String username) {
        Claims claims = Jwts.claims().subject(username).build();
        when(jwtService.validar("abc")).thenReturn(Optional.of(claims));
    }

    @Test
    void sinTokenSigueComoAnonimo() throws Exception {
        assertThat(ejecutar(null).getRequest()).isNotNull();
        assertThat(ejecutar("Basic xyz").getRequest()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService);
    }

    @Test
    void tokenValidoAutenticaConElRolDeLaBd() throws Exception {
        tokenValidoPara("gamer1");
        when(usuarios.loadUserByUsername("gamer1"))
                .thenReturn(User.withUsername("gamer1").password("x").roles("USER").build());
        ejecutar("Bearer abc");
        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertThat(auth.getName()).isEqualTo("gamer1");
        assertThat(auth.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
    }

    @Test
    void cuentaDesactivadaNoSeAutenticaAunqueElTokenSeaValido() throws Exception {
        tokenValidoPara("gamer2");
        when(usuarios.loadUserByUsername("gamer2"))
                .thenReturn(User.withUsername("gamer2").password("x").roles("USER").disabled(true).build());
        ejecutar("Bearer abc");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void usuarioBorradoOTokenInvalidoSiguenComoAnonimo() throws Exception {
        tokenValidoPara("fantasma");
        when(usuarios.loadUserByUsername("fantasma")).thenThrow(new UsernameNotFoundException("fantasma"));
        ejecutar("Bearer abc");
        when(jwtService.validar("malo")).thenReturn(Optional.empty());
        ejecutar("Bearer malo");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
