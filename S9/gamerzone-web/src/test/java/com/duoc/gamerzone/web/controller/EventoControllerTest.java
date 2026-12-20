package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.dto.EventoDetalle;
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

import static org.mockito.ArgumentMatchers.anyMap;

class EventoControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final EventoController controller = new EventoController(api, "https://gamerzone.test/eventos");

    @Test
    void laBusquedaSoloEnviaFiltrosConocidos() {
        when(api.buscar(anyMap())).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.buscar(Map.of("nombre", " copa ", "inyectado", "x"), model)).isEqualTo("buscar");
        @SuppressWarnings("unchecked")
        Map<String, String> filtros = (Map<String, String>) model.get("f");
        assertThat(filtros).containsEntry("nombre", "copa").doesNotContainKey("inyectado");
    }

    @Test
    void elDetalleArmaLosEnlacesConLaUrlConfigurada() {
        EventoDetalle e = new EventoDetalle(1L, "Copa & Torneo", "d", "V", "Torneo", "ONLINE", "Chile", "Santiago", null,
                null, null, "o", "r", "i", null, false, false, false, null, List.of(), List.of(), 0, "gamer1", null);
        when(api.detalle(1L)).thenReturn(e);
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.detalle(1L, model)).isEqualTo("evento");
        @SuppressWarnings("unchecked")
        Map<String, String> enlaces = (Map<String, String>) model.get("compartir");
        assertThat(enlaces.get("url")).isEqualTo("https://gamerzone.test/eventos/evento/1");
        assertThat(enlaces.get("whatsapp")).startsWith("https://wa.me/?text=Copa%20%26%20Torneo");
        assertThat(enlaces.get("facebook")).contains("https%3A%2F%2Fgamerzone.test");
        assertThat(enlaces).containsKey("x");
    }

    @Test
    void eliminarVuelveALaBusqueda() {
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        assertThat(controller.eliminar(3L, r)).isEqualTo("redirect:/buscar");
        verify(api).eliminarEvento(3L);
    }
}
