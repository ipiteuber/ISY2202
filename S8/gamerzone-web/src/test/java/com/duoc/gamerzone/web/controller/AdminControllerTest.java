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

class AdminControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final AdminController controller = new AdminController(api);

    @Test
    void panelListaEventosYEliminar() {
        when(api.buscar(Map.of())).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.panel(model)).isEqualTo("admin");
        assertThat(model).containsKey("eventos");
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        assertThat(controller.eliminar(4L, redirect)).isEqualTo("redirect:/admin");
        verify(api).eliminarEvento(4L);
        assertThat(redirect.getFlashAttributes().get("mensaje")).isEqualTo("Evento eliminado");
    }
}
