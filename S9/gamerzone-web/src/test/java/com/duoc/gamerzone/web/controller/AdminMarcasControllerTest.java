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

class AdminMarcasControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final AdminMarcasController controller = new AdminMarcasController(api);

    @Test
    void listaTodasLasMarcas() {
        when(api.todasLasMarcas()).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.listar(model)).isEqualTo("admin-marcas");
        assertThat(model).containsKey("marcas");
    }

    @Test
    void activaODesactivaCualquierMarca() {
        RedirectAttributesModelMap r1 = new RedirectAttributesModelMap();
        assertThat(controller.activo(4L, false, r1)).isEqualTo("redirect:/admin/marcas");
        verify(api).activarMarcaAdmin(4L, false);
        assertThat(r1.getFlashAttributes().get("mensaje")).isEqualTo("Marca desactivada");

        RedirectAttributesModelMap r2 = new RedirectAttributesModelMap();
        controller.activo(4L, true, r2);
        assertThat(r2.getFlashAttributes().get("mensaje")).isEqualTo("Marca activada");

        doThrow(new ApiException(404, "Marca no encontrada", Map.of())).when(api).activarMarcaAdmin(9L, true);
        RedirectAttributesModelMap r3 = new RedirectAttributesModelMap();
        controller.activo(9L, true, r3);
        assertThat(r3.getFlashAttributes().get("error")).isEqualTo("Marca no encontrada");
    }
}
