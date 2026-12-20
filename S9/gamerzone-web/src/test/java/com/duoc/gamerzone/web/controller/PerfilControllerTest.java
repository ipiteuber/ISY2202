package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.dto.CompartidoDto;
import com.duoc.gamerzone.web.api.dto.PerfilDto;
import com.duoc.gamerzone.web.model.Perfil;
import org.springframework.validation.BeanPropertyBindingResult;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.never;

class PerfilControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final PerfilController controller = new PerfilController(api);

    @BeforeEach
    void datos() {
        when(api.perfil()).thenReturn(new PerfilDto("gamer1", "Camila", "c@t.cl", "USER", "Cami", "avatar-1.svg",
                List.of(), true, true, false));
        when(api.opcionesPerfil()).thenReturn(Map.of("juegos", List.of("Valorant"), "avatares", List.of("avatar-1.svg")));
        when(api.misCompartidos()).thenReturn(List.of(new CompartidoDto(1L, "Copa", "gamer1", null, null)));
    }

    @Test
    void verPerfilCargaOpcionesYCompartidos() {
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.verPerfil(model)).isEqualTo("perfil");
        assertThat(model).containsKeys("perfil", "juegosDisponibles", "avatares", "compartidos");
    }

    @Test
    void guardarCorrectoRedirige() {
        Perfil p = new Perfil();
        p.setNombreJugador("Cami");
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        assertThat(controller.guardarPerfil(p, new BeanPropertyBindingResult(p, "perfil"), new ExtendedModelMap(), r))
                .isEqualTo("redirect:/perfil");
        assertThat(r.getFlashAttributes().get("guardado")).isEqualTo(true);
    }

    @Test
    void conErroresVuelveAlFormularioConLosDatosDeLaApi() {
        Perfil p = new Perfil();
        var result = new BeanPropertyBindingResult(p, "perfil");
        result.rejectValue("nombreJugador", "NotBlank", "Elige un nombre de jugador");
        assertThat(controller.guardarPerfil(p, result, new ExtendedModelMap(), new RedirectAttributesModelMap())).isEqualTo("perfil");
        assertThat(p.getNombre()).isEqualTo("Camila");
        verify(api, never()).actualizarPerfil(anyMap());

        Perfil otro = new Perfil();
        otro.setNombreJugador("Cami");
        when(api.actualizarPerfil(anyMap())).thenThrow(new ApiException(400, "No se pudo guardar", Map.of()));
        var r2 = new BeanPropertyBindingResult(otro, "perfil");
        controller.guardarPerfil(otro, r2, new ExtendedModelMap(), new RedirectAttributesModelMap());
        assertThat(r2.getGlobalError().getDefaultMessage()).isEqualTo("No se pudo guardar");
    }
}
