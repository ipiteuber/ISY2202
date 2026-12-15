package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.dto.PerfilUpdate;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PerfilServiceTest {

    private final UsuarioRepository repo = mock(UsuarioRepository.class);
    private final PerfilService servicio = new PerfilService(repo);

    @Test
    void soloGuardaAvataresYJuegosPermitidos() {
        when(repo.findByUsername("gamer1")).thenReturn(Optional.of(Datos.usuario("gamer1", Rol.USER)));
        var p = servicio.actualizar("gamer1", new PerfilUpdate(" Cami ", "../../etc/passwd",
                List.of("Valorant", "Valorant", "JuegoFalso"), true, null, true));
        assertThat(p.nombreJugador()).isEqualTo("Cami");
        assertThat(p.avatar()).isEqualTo("avatar-1.svg");
        assertThat(p.juegos()).containsExactly("Valorant");
        assertThat(p.notificarNuevosEventos()).isFalse();

        var sinJuegos = servicio.actualizar("gamer1", new PerfilUpdate("Cami", "avatar-3.svg", null, false, true, false));
        assertThat(sinJuegos.juegos()).isEmpty();
        assertThat(sinJuegos.avatar()).isEqualTo("avatar-3.svg");
    }

    @Test
    void obtenerUsuarioInexistente() {
        when(repo.findByUsername("nadie")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.obtener("nadie")).isInstanceOf(ResponseStatusException.class);
        when(repo.findByUsername("gamer1")).thenReturn(Optional.of(Datos.usuario("gamer1", Rol.USER)));
        assertThat(servicio.obtener("gamer1").username()).isEqualTo("gamer1");
    }
}
