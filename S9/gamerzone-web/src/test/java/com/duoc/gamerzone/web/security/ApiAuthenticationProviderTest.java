package com.duoc.gamerzone.web.security;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.ApiNoDisponibleException;
import com.duoc.gamerzone.web.api.dto.LoginResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.net.ConnectException;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiAuthenticationProviderTest {

    private final ApiClient api = mock(ApiClient.class);
    private final ApiAuthenticationProvider provider = new ApiAuthenticationProvider(api);

    private UsernamePasswordAuthenticationToken intento(String clave) {
        return new UsernamePasswordAuthenticationToken("gamer1", clave);
    }

    @Test
    void loginCorrectoGuardaElTokenYElRol() {
        when(api.login("gamer1", "Gamer2026")).thenReturn(Optional.of(
                new LoginResponse("jwt", "Bearer", "gamer1", "USER", Instant.now().plusSeconds(600), "r1", Instant.now().plusSeconds(3600))));
        var auth = provider.authenticate(intento("Gamer2026"));
        assertThat(auth.getName()).isEqualTo("gamer1");
        assertThat(auth.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
        assertThat(((TokenApi) auth.getDetails()).vigente(Instant.now(), r -> null)).isEqualTo("jwt");
        assertThat(((TokenApi) auth.getDetails()).refresh()).isEqualTo("r1");
        assertThat(auth.getCredentials()).isNull();
    }

    @Test
    void cadaErrorDeLaApiTieneSuExcepcion() {
        when(api.login("gamer1", "mala")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> provider.authenticate(intento("mala"))).isInstanceOf(BadCredentialsException.class);
        when(api.login("gamer1", "caida")).thenThrow(new ApiNoDisponibleException(new ConnectException()));
        assertThatThrownBy(() -> provider.authenticate(intento("caida"))).isInstanceOf(AuthenticationServiceException.class);
        when(api.login("gamer1", "bloq")).thenThrow(new ApiException(429, "Demasiados intentos", Map.of()));
        assertThatThrownBy(() -> provider.authenticate(intento("bloq"))).isInstanceOf(LockedException.class);
        when(api.login("gamer1", "off")).thenThrow(new ApiException(403, "Cuenta desactivada", Map.of()));
        assertThatThrownBy(() -> provider.authenticate(intento("off"))).isInstanceOf(DisabledException.class);
        when(api.login("gamer1", "raro")).thenThrow(new ApiException(500, "Error", Map.of()));
        assertThatThrownBy(() -> provider.authenticate(intento("raro"))).isInstanceOf(AuthenticationServiceException.class);
    }

    @Test
    void soloSoportaUsuarioYClave() {
        assertThat(provider.supports(UsernamePasswordAuthenticationToken.class)).isTrue();
        assertThat(provider.supports(String.class)).isFalse();
    }
}
