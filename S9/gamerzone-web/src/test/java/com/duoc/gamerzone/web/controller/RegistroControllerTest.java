package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.model.RegistroForm;
import org.springframework.validation.BeanPropertyBindingResult;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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

class RegistroControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final RegistroController controller = new RegistroController(api);

    private RegistroForm form(String clave, String confirmar) {
        RegistroForm f = new RegistroForm();
        f.setNombre("Ana");
        f.setUsername("ana_2026");
        f.setEmail("ana@test.cl");
        f.setPassword(clave);
        f.setConfirmarPassword(confirmar);
        return f;
    }

    @Test
    void formulario() {
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.formulario(model)).isEqualTo("registro");
        assertThat(model).containsKey("registro");
    }

    @Test
    void registroCorrectoVaAlLogin() {
        RegistroForm f = form("Clave2026", "Clave2026");
        RedirectAttributesModelMap r = new RedirectAttributesModelMap();
        assertThat(controller.registrar(f, new BeanPropertyBindingResult(f, "registro"), r)).isEqualTo("redirect:/login");
        assertThat(r.getFlashAttributes().get("registrado")).isEqualTo("ana_2026");
    }

    @Test
    void clavesDistintasNoLlamanALaApi() {
        RegistroForm f = form("Clave2026", "Otra2026");
        var result = new BeanPropertyBindingResult(f, "registro");
        assertThat(controller.registrar(f, result, new RedirectAttributesModelMap())).isEqualTo("registro");
        assertThat(result.getFieldError("confirmarPassword")).isNotNull();
        verify(api, never()).registrar(anyMap());
        RegistroForm sinClave = form(null, null);
        var sinClaveResult = new BeanPropertyBindingResult(sinClave, "registro");
        sinClaveResult.rejectValue("password", "NotBlank", "Ingresa una contraseña");
        assertThat(controller.registrar(sinClave, sinClaveResult, new RedirectAttributesModelMap())).isEqualTo("registro");
    }

    @Test
    void erroresDeLaApiPorCampoOGenerales() {
        RegistroForm f = form("Clave2026", "Clave2026");
        doThrow(new ApiException(409, "Datos inválidos", Map.of("username", "Ese usuario ya existe"))).when(api).registrar(anyMap());
        var r1 = new BeanPropertyBindingResult(f, "registro");
        controller.registrar(f, r1, new RedirectAttributesModelMap());
        assertThat(r1.getFieldError("username").getDefaultMessage()).isEqualTo("Ese usuario ya existe");

        doThrow(new ApiException(500, "Error al comunicarse con la API", Map.of())).when(api).registrar(anyMap());
        var r2 = new BeanPropertyBindingResult(f, "registro");
        controller.registrar(f, r2, new RedirectAttributesModelMap());
        assertThat(r2.getGlobalError().getDefaultMessage()).isEqualTo("Error al comunicarse con la API");
    }

    @Test
    @SuppressWarnings("unchecked")
    void registroDeEmpresaMandaTipoYNombreDeEmpresa() {
        RegistroForm f = form("Clave2026", "Clave2026");
        f.setTipo("EMPRESA");
        f.setEmpresa("  HyperByte SpA ");
        controller.registrar(f, new BeanPropertyBindingResult(f, "registro"), new RedirectAttributesModelMap());
        ArgumentCaptor<Map<String, String>> datos = ArgumentCaptor.forClass(Map.class);
        verify(api).registrar(datos.capture());
        assertThat(datos.getValue()).containsEntry("tipo", "EMPRESA").containsEntry("empresa", "HyperByte SpA");

        doThrow(new ApiException(400, "Datos inválidos", Map.of("empresaValida", "Ingresa el nombre de la empresa")))
                .when(api).registrar(anyMap());
        var result = new BeanPropertyBindingResult(f, "registro");
        controller.registrar(f, result, new RedirectAttributesModelMap());
        assertThat(result.getFieldError("empresa").getDefaultMessage()).isEqualTo("Ingresa el nombre de la empresa");
    }
}
