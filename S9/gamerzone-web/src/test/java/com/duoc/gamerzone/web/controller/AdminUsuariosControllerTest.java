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

class AdminUsuariosControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final AdminUsuariosController controller = new AdminUsuariosController(api);

    @Test
    void listaUsuarios() {
        when(api.usuarios()).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.listar(model)).isEqualTo("admin-usuarios");
        assertThat(model).containsKey("usuarios");
    }

    @Test
    void cambiaRolYEstadoMostrandoElResultado() {
        RedirectAttributesModelMap r1 = new RedirectAttributesModelMap();
        assertThat(controller.cambiarRol(2L, "ADMIN", r1)).isEqualTo("redirect:/admin/usuarios");
        verify(api).cambiarRol(2L, "ADMIN");
        assertThat(r1.getFlashAttributes().get("mensaje")).isEqualTo("Rol actualizado");

        RedirectAttributesModelMap r2 = new RedirectAttributesModelMap();
        controller.cambiarActivo(2L, false, r2);
        assertThat(r2.getFlashAttributes().get("mensaje")).isEqualTo("Cuenta desactivada");
        RedirectAttributesModelMap r3 = new RedirectAttributesModelMap();
        controller.cambiarActivo(2L, true, r3);
        assertThat(r3.getFlashAttributes().get("mensaje")).isEqualTo("Cuenta activada");
    }

    @Test
    void muestraElErrorDeLaApi() {
        doThrow(new ApiException(409, "No puedes cambiar tu propio rol", Map.of())).when(api).cambiarRol(1L, "USER");
        doThrow(new ApiException(409, "Debe quedar al menos un administrador activo", Map.of())).when(api).cambiarActivo(1L, false);
        RedirectAttributesModelMap r1 = new RedirectAttributesModelMap();
        controller.cambiarRol(1L, "USER", r1);
        assertThat(r1.getFlashAttributes().get("error")).isEqualTo("No puedes cambiar tu propio rol");
        RedirectAttributesModelMap r2 = new RedirectAttributesModelMap();
        controller.cambiarActivo(1L, false, r2);
        assertThat(r2.getFlashAttributes().get("error")).isEqualTo("Debe quedar al menos un administrador activo");
    }
}
