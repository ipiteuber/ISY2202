package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.dto.MarcaDto;
import com.duoc.gamerzone.web.model.MarcaForm;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmpresaControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final EmpresaController controller = new EmpresaController(api);
    private final MarcaDto marca = new MarcaDto(1L, "HyperByte", "s", "#7c3aed", true, "HyperByte SpA",
            List.of("INICIO"), List.of());

    private MarcaForm form() {
        MarcaForm f = new MarcaForm();
        f.setMarca("HyperByte");
        f.setSlogan("s");
        return f;
    }

    @Test
    void listaYAbreLosFormularios() {
        when(api.misMarcas()).thenReturn(List.of(marca));
        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.listar(model)).isEqualTo("empresa-marcas");
        assertThat(model).containsKey("marcas");

        ExtendedModelMap nueva = new ExtendedModelMap();
        assertThat(controller.nueva(nueva)).isEqualTo("empresa-marca-form");
        assertThat(nueva).containsKeys("marca", "secciones", "eventos").containsEntry("marcaId", null);

        ExtendedModelMap editar = new ExtendedModelMap();
        controller.editar(1L, editar);
        assertThat(((MarcaForm) editar.get("marca")).getMarca()).isEqualTo("HyperByte");
        assertThat(editar).containsEntry("marcaId", 1L);
    }

    @Test
    void noSePuedeEditarUnaMarcaQueNoEsDeLaEmpresa() {
        when(api.misMarcas()).thenReturn(List.of(marca));
        assertThatThrownBy(() -> controller.editar(3L, new ExtendedModelMap()))
                .isInstanceOf(ApiException.class).hasMessage("Marca no encontrada");
    }

    @Test
    void creaYActualiza() {
        MarcaForm f = form();
        RedirectAttributesModelMap r1 = new RedirectAttributesModelMap();
        assertThat(controller.crear(f, new BeanPropertyBindingResult(f, "marca"), new ExtendedModelMap(), r1))
                .isEqualTo("redirect:/empresa/marcas");
        verify(api).crearMarca(f.aMapa());
        assertThat(r1.getFlashAttributes().get("mensaje")).isEqualTo("Marca creada");

        RedirectAttributesModelMap r2 = new RedirectAttributesModelMap();
        controller.actualizar(1L, f, new BeanPropertyBindingResult(f, "marca"), new ExtendedModelMap(), r2);
        verify(api).actualizarMarca(1L, f.aMapa());
        assertThat(r2.getFlashAttributes().get("mensaje")).isEqualTo("Marca actualizada");
    }

    @Test
    void conErroresVuelveAlFormulario() {
        MarcaForm f = form();
        var result = new BeanPropertyBindingResult(f, "marca");
        result.rejectValue("color", "Pattern", "El color no es válido");
        assertThat(controller.crear(f, result, new ExtendedModelMap(), new RedirectAttributesModelMap()))
                .isEqualTo("empresa-marca-form");
        verify(api, never()).crearMarca(anyMap());

        doThrow(new ApiException(409, "Puedes tener hasta 10 marcas", Map.of())).when(api).crearMarca(anyMap());
        var r1 = new BeanPropertyBindingResult(f, "marca");
        controller.crear(f, r1, new ExtendedModelMap(), new RedirectAttributesModelMap());
        assertThat(r1.getGlobalError().getDefaultMessage()).isEqualTo("Puedes tener hasta 10 marcas");

        doThrow(new ApiException(400, "Datos inválidos", Map.of("slogan", "Máximo 120 caracteres")))
                .when(api).actualizarMarca(1L, f.aMapa());
        var r2 = new BeanPropertyBindingResult(f, "marca");
        controller.actualizar(1L, f, r2, new ExtendedModelMap(), new RedirectAttributesModelMap());
        assertThat(r2.getFieldError("slogan").getDefaultMessage()).isEqualTo("Máximo 120 caracteres");
    }

    @Test
    void pausaYActivaLaPublicidad() {
        RedirectAttributesModelMap r1 = new RedirectAttributesModelMap();
        controller.activo(1L, false, r1);
        verify(api).activarMarca(1L, false);
        assertThat(r1.getFlashAttributes().get("mensaje")).isEqualTo("Publicidad pausada");

        RedirectAttributesModelMap r2 = new RedirectAttributesModelMap();
        controller.activo(1L, true, r2);
        assertThat(r2.getFlashAttributes().get("mensaje")).isEqualTo("Publicidad activada");

        doThrow(new ApiException(404, "Marca no encontrada", Map.of())).when(api).activarMarca(3L, true);
        RedirectAttributesModelMap r3 = new RedirectAttributesModelMap();
        controller.activo(3L, true, r3);
        assertThat(r3.getFlashAttributes().get("error")).isEqualTo("Marca no encontrada");
    }
}
