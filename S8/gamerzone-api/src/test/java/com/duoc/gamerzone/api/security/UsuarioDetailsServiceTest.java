package com.duoc.gamerzone.api.security;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UsuarioDetailsServiceTest {

    private final UsuarioRepository repo = mock(UsuarioRepository.class);
    private final UsuarioDetailsService servicio = new UsuarioDetailsService(repo);

    @Test
    void cargaUsuarioConSuRolYEstado() {
        Usuario admin = Datos.usuario("admin", Rol.ADMIN);
        when(repo.findByUsername("admin")).thenReturn(Optional.of(admin));
        var detalle = servicio.loadUserByUsername("admin");
        assertThat(detalle.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
        assertThat(detalle.isEnabled()).isTrue();

        admin.setActivo(false);
        assertThat(servicio.loadUserByUsername("admin").isEnabled()).isFalse();
    }

    @Test
    void usuarioInexistente() {
        when(repo.findByUsername("nadie")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.loadUserByUsername("nadie")).isInstanceOf(UsernameNotFoundException.class);
    }
}
