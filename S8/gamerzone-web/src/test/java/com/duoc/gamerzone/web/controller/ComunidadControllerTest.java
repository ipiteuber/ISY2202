package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.dto.ComentarioDto;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

class ComunidadControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final ComunidadController controller = new ComunidadController(api);

    @Test
    void entregaElArchivoConElTipoQueDiceLaApi() {
        when(api.media(7L)).thenReturn(ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(new byte[]{1}));
        var r = controller.media(7L);
        assertThat(r.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(r.getHeaders().getCacheControl()).contains("private");
        when(api.media(8L)).thenReturn(ResponseEntity.ok().body(null));
        assertThat(controller.media(8L).getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_OCTET_STREAM);
    }

    @Test
    void comentarioEnRevisionAvisaAlAutor() {
        when(api.comentar(1L, "Eres un idiota")).thenReturn(new ComentarioDto(3L, "gamer1", "Eres un idiota", null,
                "PENDIENTE", "Puede contener lenguaje ofensivo"));
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        assertThat(controller.comentar(1L, "Eres un idiota", r)).isEqualTo("redirect:/evento/1");
        assertThat((String) r.getFlashAttributes().get("aviso")).contains("en revisión", "lenguaje ofensivo");
    }

    @Test
    void comentarioNormalSePublica() {
        when(api.comentar(1L, "Buen evento")).thenReturn(new ComentarioDto(3L, "gamer1", "Buen evento", null, "PUBLICADO", null));
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        controller.comentar(1L, "Buen evento", r);
        assertThat(r.getFlashAttributes().get("mensaje")).isEqualTo("Comentario publicado");
        RedirectAttributesModelMap sinRespuesta = new RedirectAttributesModelMap();
        controller.comentar(1L, "otro", sinRespuesta);
        assertThat(sinRespuesta.getFlashAttributes().get("mensaje")).isEqualTo("Comentario publicado");
    }

    @Test
    void erroresDeLaApiSeMuestranEnElDetalle() {
        when(api.comentar(1L, "")).thenThrow(new ApiException(400, "Datos inválidos", Map.of("texto", "Escribe un comentario")));
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        controller.comentar(1L, "", r);
        assertThat(r.getFlashAttributes().get("error")).isEqualTo("Escribe un comentario");
        doThrow(new ApiException(403, "Solo puedes eliminar tus propios comentarios", Map.of()))
                .when(api).eliminarComentario(9L);
        RedirectAttributesModelMap r2 = new RedirectAttributesModelMap();
        controller.eliminarComentario(1L, 9L, r2);
        assertThat(r2.getFlashAttributes().get("error")).isEqualTo("Solo puedes eliminar tus propios comentarios");
    }

    @Test
    void subirArchivoVacioIlegibleOValido() throws IOException {
        RedirectAttributesModelMap vacio = new RedirectAttributesModelMap();
        controller.subirMedia(1L, new MockMultipartFile("archivo", new byte[0]), vacio);
        assertThat(vacio.getFlashAttributes().get("error")).isEqualTo("Selecciona una foto o un video");

        MultipartFile roto = mock(MultipartFile.class);
        when(roto.getBytes()).thenThrow(new IOException("disco"));
        RedirectAttributesModelMap ilegible = new RedirectAttributesModelMap();
        controller.subirMedia(1L, roto, ilegible);
        assertThat(ilegible.getFlashAttributes().get("error")).isEqualTo("No se pudo leer el archivo");

        RedirectAttributesModelMap ok = new RedirectAttributesModelMap();
        controller.subirMedia(1L, new MockMultipartFile("archivo", new byte[]{1}), ok);
        verify(api).subirMedia(eq(1L), any());
        assertThat(ok.getFlashAttributes().get("mensaje")).isEqualTo("Archivo agregado al evento");
    }

    @Test
    void eliminarValorarYCompartir() {
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        controller.eliminarMedia(1L, 7L, r);
        verify(api).eliminarMedia(7L);
        controller.eliminarComentario(1L, 3L, r);
        verify(api).eliminarComentario(3L);
        controller.valorar(1L, 5, r);
        verify(api).valorar(1L, 5);
        controller.compartir(1L, "Vamos", r);
        verify(api).compartir(1L, "Vamos");
        assertThat(r.getFlashAttributes().get("mensaje")).isEqualTo("Compartiste el evento con la comunidad");
    }
}
