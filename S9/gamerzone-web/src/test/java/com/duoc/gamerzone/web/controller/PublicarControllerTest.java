package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.dto.EventoDetalle;
import com.duoc.gamerzone.web.model.EventoForm;
import org.springframework.validation.BeanPropertyBindingResult;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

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

class PublicarControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final PublicarController controller = new PublicarController(api);

    private EventoForm form(String fotos) {
        EventoForm f = new EventoForm();
        f.setNombre("Copa");
        f.setFechaHora(LocalDateTime.of(2030, 1, 1, 10, 0));
        f.setFotos(fotos);
        return f;
    }

    @Test
    void formularioVacio() {
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.formulario(model)).isEqualTo("publicar");
        assertThat(model).containsKey("form");
    }

    @Test
    @SuppressWarnings("unchecked")
    void publicaYEnviaUnaFotoPorLinea() {
        when(api.crearEvento(anyMap())).thenReturn(new EventoDetalle(9L, "Copa", "d", "V", "T", "ONLINE", "Chile",
                "Santiago", null, null, null, "o", "r", "i", null, false, false, false, null, List.of(), List.of(), 0,
                "gamer1", null));
        EventoForm f = form("copa-lol-1.svg\n\n speedrun-1.svg ");
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        assertThat(controller.publicar(f, new BeanPropertyBindingResult(f, "form"), r)).isEqualTo("redirect:/evento/9");
        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(api).crearEvento(captor.capture());
        assertThat((Object[]) captor.getValue().get("fotos")).containsExactly("copa-lol-1.svg", "speedrun-1.svg");
        assertThat(r.getFlashAttributes().get("mensaje")).isEqualTo("Evento publicado: Copa");

        EventoForm sinFotos = form(null);
        controller.publicar(sinFotos, new BeanPropertyBindingResult(sinFotos, "form"), new RedirectAttributesModelMap());
    }

    @Test
    void erroresDelFormularioODeLaApi() {
        EventoForm f = form(null);
        var invalido = new BeanPropertyBindingResult(f, "form");
        invalido.rejectValue("nombre", "NotBlank", "Obligatorio");
        assertThat(controller.publicar(f, invalido, new RedirectAttributesModelMap())).isEqualTo("publicar");

        when(api.crearEvento(anyMap())).thenThrow(new ApiException(400, "Datos inválidos",
                Map.of("ciudad", "Ciudad no válida", "otro", "Revisa los datos")));
        var result = new BeanPropertyBindingResult(f, "form");
        assertThat(controller.publicar(f, result, new RedirectAttributesModelMap())).isEqualTo("publicar");
        assertThat(result.getFieldError("ciudad").getDefaultMessage()).isEqualTo("Ciudad no válida");
        assertThat(result.getGlobalError().getDefaultMessage()).isEqualTo("Revisa los datos");
    }

    @Test
    void errorDeLaApiSinDetalle() {
        EventoForm f = form(null);
        when(api.crearEvento(anyMap())).thenThrow(new ApiException(500, "Error al comunicarse con la API", Map.of()));
        var result = new BeanPropertyBindingResult(f, "form");
        controller.publicar(f, result, new RedirectAttributesModelMap());
        assertThat(result.getGlobalError().getDefaultMessage()).isEqualTo("Error al comunicarse con la API");
    }
}
