package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ModeracionControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final ModeracionController controller = new ModeracionController(api);

    @Test
    void filtraPorEstadoValido() {
        when(api.comentariosModeracion("RECHAZADO")).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.listar("RECHAZADO", model)).isEqualTo("admin-comentarios");
        assertThat(model).containsEntry("estado", "RECHAZADO");
        ExtendedModelMap otro = new ExtendedModelMap();
        controller.listar("<script>", otro);
        assertThat(otro).containsEntry("estado", "PENDIENTE");
        verify(api).comentariosModeracion("PENDIENTE");
    }

    @Test
    void apruebaYRechaza() {
        RedirectAttributesModelMap r1 = new RedirectAttributesModelMap();
        assertThat(controller.aprobar(5L, r1)).isEqualTo("redirect:/admin/comentarios");
        verify(api).moderarComentario(5L, "PUBLICADO");
        assertThat(r1.getFlashAttributes().get("mensaje")).isEqualTo("Comentario publicado");
        RedirectAttributesModelMap r2 = new RedirectAttributesModelMap();
        controller.rechazar(5L, r2);
        verify(api).moderarComentario(5L, "RECHAZADO");
        assertThat(r2.getFlashAttributes().get("mensaje")).isEqualTo("Comentario rechazado");
    }

    @Test
    void errorDeLaApi() {
        doThrow(new ApiException(404, "Comentario no encontrado", Map.of())).when(api).moderarComentario(9L, "PUBLICADO");
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        controller.aprobar(9L, r);
        assertThat(r.getFlashAttributes().get("error")).isEqualTo("Comentario no encontrado");
    }
}
