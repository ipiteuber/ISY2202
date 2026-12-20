package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.LoginRequest;
import com.duoc.gamerzone.api.dto.RegistroRequest;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import com.duoc.gamerzone.api.security.IntentosLogin;
import com.duoc.gamerzone.api.security.JwtService;
import com.duoc.gamerzone.api.security.RefreshTokenService;
import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final AuthenticationManager manager = mock(AuthenticationManager.class);
    private final JwtService jwt = mock(JwtService.class);
    private final UsuarioRepository repo = mock(UsuarioRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final IntentosLogin intentos = mock(IntentosLogin.class);
    private final RefreshTokenService refresh = mock(RefreshTokenService.class);
    private final AuthService servicio = new AuthService(manager, jwt, refresh, repo, encoder, intentos);

    @Test
    void loginCorrectoEntregaTokenYLimpiaFallos() {
        when(manager.authenticate(any())).thenReturn(new UsernamePasswordAuthenticationToken("gamer1", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))));
        Instant expira = Instant.now().plusSeconds(3600);
        when(jwt.calcularExpiracion()).thenReturn(expira);
        when(jwt.generarToken("gamer1", "USER", expira)).thenReturn("jwt");
        Usuario gamer1 = Datos.usuario("gamer1", Rol.USER);
        when(repo.findByUsername("gamer1")).thenReturn(Optional.of(gamer1));
        when(refresh.emitir(gamer1)).thenReturn(new RefreshTokenService.Emitido(gamer1, "refresh", expira));
        var r = servicio.login(new LoginRequest("gamer1", "Gamer2026"));
        assertThat(r.token()).isEqualTo("jwt");
        assertThat(r.rol()).isEqualTo("USER");
        assertThat(r.refreshToken()).isEqualTo("refresh");
        verify(intentos).limpiar("gamer1");
    }

    @Test
    void renovarEntregaUnTokenNuevoConElRolActual() {
        Usuario empresa = Datos.usuario("hyperbyte", Rol.EMPRESA);
        Instant expira = Instant.now().plusSeconds(900);
        when(refresh.renovar("viejo")).thenReturn(new RefreshTokenService.Emitido(empresa, "nuevo", expira));
        when(jwt.calcularExpiracion()).thenReturn(expira);
        when(jwt.generarToken("hyperbyte", "EMPRESA", expira)).thenReturn("jwt2");
        var r = servicio.renovar("viejo");
        assertThat(r.token()).isEqualTo("jwt2");
        assertThat(r.refreshToken()).isEqualTo("nuevo");
        servicio.cerrarSesion("nuevo");
        verify(refresh).cerrar("nuevo");
    }

    @Test
    void registroDeEmpresaCreaRolEmpresaConSuNombre() {
        when(encoder.encode("Clave2026")).thenReturn("hash");
        servicio.registrar(new RegistroRequest("Paula", "hyper", "p@h.cl", "Clave2026", "EMPRESA", " HyperByte SpA "));
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().getRol()).isEqualTo(Rol.EMPRESA);
        assertThat(captor.getValue().getEmpresa()).isEqualTo("HyperByte SpA");
    }

    @Test
    void claveIncorrectaCuentaComoFallo() {
        when(manager.authenticate(any())).thenThrow(new BadCredentialsException("mal"));
        assertThatThrownBy(() -> servicio.login(new LoginRequest("gamer1", "mala"))).isInstanceOf(BadCredentialsException.class);
        verify(intentos).registrarFallo("gamer1");
    }

    @Test
    void cuentaDesactivadaNoSumaFallos() {
        when(manager.authenticate(any())).thenThrow(new DisabledException("off"));
        assertThatThrownBy(() -> servicio.login(new LoginRequest("gamer2", "x"))).isInstanceOf(DisabledException.class);
        verify(intentos, never()).registrarFallo(any());
    }

    @Test
    void usuarioBloqueadoRecibe429SinIntentarLogin() {
        when(intentos.estaBloqueado("gamer1")).thenReturn(true);
        assertThatThrownBy(() -> servicio.login(new LoginRequest("gamer1", "x")))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("429");
        verify(manager, never()).authenticate(any());
    }

    @Test
    void registroSiempreCreaUserConClaveEncriptada() {
        when(encoder.encode("Clave2026")).thenReturn("hash");
        servicio.registrar(new RegistroRequest(" Ana ", "ana_2026", "ANA@Test.cl", "Clave2026"));
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().getRol()).isEqualTo(Rol.USER);
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("hash");
        assertThat(captor.getValue().getEmail()).isEqualTo("ana@test.cl");
        assertThat(captor.getValue().getNombre()).isEqualTo("Ana");
    }

    @Test
    void registroRechazaUsuarioOCorreoRepetido() {
        when(repo.existsByUsername("gamer1")).thenReturn(true);
        assertThatThrownBy(() -> servicio.registrar(new RegistroRequest("A", "gamer1", "a@t.cl", "Clave2026")))
                .hasMessageContaining("409");
        when(repo.existsByEmailIgnoreCase("g@t.cl")).thenReturn(true);
        assertThatThrownBy(() -> servicio.registrar(new RegistroRequest("A", "nuevo", "g@t.cl", "Clave2026")))
                .hasMessageContaining("correo");
    }
}
