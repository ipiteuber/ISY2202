package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.MediaDto;
import com.duoc.gamerzone.api.model.Media;
import com.duoc.gamerzone.api.model.TipoMedia;
import com.duoc.gamerzone.api.service.MediaService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MediaControllerTest {

    private final MediaService servicio = mock(MediaService.class);
    private final MediaController controller = new MediaController(servicio);

    private static Authentication auth(String user, String rol) {
        return new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
    }

    @Test
    void entregaElArchivoConSuTipoEnLineaYCachePrivado() {
        Media m = new Media();
        m.setContentType("image/png");
        m.setDatos(new byte[]{1, 2});
        when(servicio.obtener(7L)).thenReturn(m);
        var r = controller.ver(7L);
        assertThat(r.getHeaders().getContentType().toString()).isEqualTo("image/png");
        assertThat(r.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION)).startsWith("inline");
        assertThat(r.getHeaders().getCacheControl()).contains("private");
        assertThat(r.getBody()).containsExactly(1, 2);
    }

    @Test
    void subirYEliminar() {
        var archivo = new MockMultipartFile("archivo", new byte[]{1});
        when(servicio.subir(1L, archivo, "gamer1", false)).thenReturn(new MediaDto(3L, TipoMedia.FOTO));
        assertThat(controller.subir(1L, archivo, auth("gamer1", "USER")).id()).isEqualTo(3L);
        controller.eliminar(3L, auth("gamer1", "USER"));
        verify(servicio).eliminar(3L, "gamer1", false);
    }
}
