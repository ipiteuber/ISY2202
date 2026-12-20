package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import com.duoc.gamerzone.api.security.RefreshTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioAdminServiceTest {

    private final UsuarioRepository repo = mock(UsuarioRepository.class);
    private final RefreshTokenService refresh = mock(RefreshTokenService.class);
    private final UsuarioAdminService servicio = new UsuarioAdminService(repo, refresh);

    private Usuario guardado(String username, Rol rol, long id) {
        Usuario u = Datos.conId(Datos.usuario(username, rol), id);
        when(repo.findById(id)).thenReturn(Optional.of(u));
        return u;
    }

    @Test
    void listaUsuarios() {
        when(repo.findAllByOrderByIdAsc()).thenReturn(List.of(Datos.usuario("admin", Rol.ADMIN), Datos.usuario("gamer1", Rol.USER)));
        assertThat(servicio.listar()).extracting("username").containsExactly("admin", "gamer1");
    }

    @Test
    void promueveYQuitaAdministradores() {
        Usuario u = guardado("gamer1", Rol.USER, 2L);
        assertThat(servicio.cambiarRol(2L, Rol.ADMIN, "admin").rol()).isEqualTo("ADMIN");
        when(repo.countByRolAndActivoTrue(Rol.ADMIN)).thenReturn(2L);
        assertThat(servicio.cambiarRol(2L, Rol.USER, "admin").rol()).isEqualTo("USER");
        assertThat(u.getRol()).isEqualTo(Rol.USER);
    }

    @Test
    void nadieCambiaSuPropioRolNiSeDesactivaASiMismo() {
        guardado("admin", Rol.ADMIN, 1L);
        assertThatThrownBy(() -> servicio.cambiarRol(1L, Rol.USER, "ADMIN")).hasMessageContaining("propio rol");
        assertThatThrownBy(() -> servicio.cambiarActivo(1L, false, "admin")).hasMessageContaining("propia cuenta");
    }

    @Test
    void siempreQuedaUnAdministradorActivo() {
        guardado("admin2", Rol.ADMIN, 4L);
        when(repo.countByRolAndActivoTrue(Rol.ADMIN)).thenReturn(1L);
        assertThatThrownBy(() -> servicio.cambiarRol(4L, Rol.USER, "admin")).hasMessageContaining("al menos un administrador");
        assertThatThrownBy(() -> servicio.cambiarActivo(4L, false, "admin")).hasMessageContaining("al menos un administrador");
    }

    @Test
    void unAdminYaDesactivadoSePuedeDegradar() {
        Usuario u = guardado("admin3", Rol.ADMIN, 5L);
        u.setActivo(false);
        assertThat(servicio.cambiarRol(5L, Rol.USER, "admin").rol()).isEqualTo("USER");
    }

    @Test
    void activaYDesactivaCuentas() {
        guardado("gamer2", Rol.USER, 3L);
        assertThat(servicio.cambiarActivo(3L, false, "admin").activo()).isFalse();
        assertThat(servicio.cambiarActivo(3L, true, "admin").activo()).isTrue();
        // Desactivar cierra todas sus sesiones abiertas
        verify(refresh).revocarTodos(3L);
    }

    @Test
    void usuarioInexistente() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.cambiarActivo(99L, true, "admin"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("404");
    }
}
