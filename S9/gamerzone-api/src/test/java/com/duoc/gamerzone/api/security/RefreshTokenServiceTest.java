package com.duoc.gamerzone.api.security;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.RefreshToken;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RefreshTokenServiceTest {

    private final RefreshTokenRepository repo = mock(RefreshTokenRepository.class);
    private final RefreshTokenService servicio = new RefreshTokenService(repo, 7);
    private final Usuario gamer1 = Datos.conId(Datos.usuario("gamer1", Rol.USER), 2L);

    private RefreshToken guardadoCon(String valor, Instant expira) {
        RefreshToken t = new RefreshToken(gamer1, RefreshTokenService.hash(valor), "familia-1", expira);
        when(repo.findByTokenHash(RefreshTokenService.hash(valor))).thenReturn(Optional.of(t));
        return t;
    }

    @Test
    void alEmitirGuardaElHashYNoElToken() {
        var emitido = servicio.emitir(gamer1);
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repo).save(captor.capture());
        assertThat(emitido.valor()).hasSizeGreaterThanOrEqualTo(43);
        assertThat(captor.getValue().getTokenHash())
                .isEqualTo(RefreshTokenService.hash(emitido.valor()))
                .isNotEqualTo(emitido.valor())
                .hasSize(64);
        assertThat(emitido.expira()).isBetween(Instant.now().plus(6, ChronoUnit.DAYS), Instant.now().plus(8, ChronoUnit.DAYS));
        verify(repo).borrarVencidos(any());
    }

    @Test
    void cadaLoginTieneUnTokenDistinto() {
        assertThat(servicio.emitir(gamer1).valor()).isNotEqualTo(servicio.emitir(gamer1).valor());
    }

    @Test
    void renovarRotaElTokenYMantieneLaFamilia() {
        RefreshToken actual = guardadoCon("token-1", Instant.now().plusSeconds(600));
        var nuevo = servicio.renovar("token-1");
        assertThat(actual.isRevocado()).isTrue();
        assertThat(nuevo.valor()).isNotEqualTo("token-1");
        assertThat(nuevo.usuario()).isSameAs(gamer1);
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().getFamilia()).isEqualTo("familia-1");
    }

    @Test
    void reutilizarUnTokenYaUsadoCierraTodasLasSesiones() {
        RefreshToken robado = guardadoCon("token-1", Instant.now().plusSeconds(600));
        robado.revocar();
        assertThatThrownBy(() -> servicio.renovar("token-1"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("401").hasMessageContaining("uso indebido");
        verify(repo).revocarDelUsuario(2L);
        verify(repo, never()).save(any());
    }

    @Test
    void tokenVencidoOCuentaDesactivadaNoRenuevan() {
        guardadoCon("vencido", Instant.now().minusSeconds(1));
        assertThatThrownBy(() -> servicio.renovar("vencido")).hasMessageContaining("expiró");
        guardadoCon("vigente", Instant.now().plusSeconds(600));
        gamer1.setActivo(false);
        assertThatThrownBy(() -> servicio.renovar("vigente")).hasMessageContaining("expiró");
        verify(repo, org.mockito.Mockito.times(2)).revocarFamilia("familia-1");
        verify(repo, never()).save(any());
    }

    @Test
    void tokenInventadoResponde401() {
        assertThatThrownBy(() -> servicio.renovar("no-existe")).hasMessageContaining("401");
    }

    @Test
    void cerrarSesionRevocaLaFamiliaYToleraTokensDesconocidos() {
        guardadoCon("token-1", Instant.now().plusSeconds(600));
        servicio.cerrar("token-1");
        verify(repo).revocarFamilia("familia-1");
        servicio.cerrar("otro");
        servicio.revocarTodos(2L);
        verify(repo).revocarDelUsuario(2L);
    }
}
