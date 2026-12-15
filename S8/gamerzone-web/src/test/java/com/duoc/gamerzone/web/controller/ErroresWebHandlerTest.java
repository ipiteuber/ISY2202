package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ErroresWebHandlerTest {

    private final ErroresWebHandler handler = new ErroresWebHandler();

    @Test
    void sesionExpiradaCierraSesionYVuelveAlLogin() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.getSession(true);
        assertThat(handler.sesionExpirada(req, new MockHttpServletResponse())).isEqualTo("redirect:/login?expirada");
        assertThat(req.getSession(false)).isNull();
    }

    @Test
    void erroresMuestranUnMensajeClaro() {
        MockHttpServletResponse res = new MockHttpServletResponse();
        var caida = handler.apiCaida(res);
        assertThat(res.getStatus()).isEqualTo(503);
        assertThat(caida.getViewName()).isEqualTo("error");

        MockHttpServletResponse res2 = new MockHttpServletResponse();
        var api = handler.errorApi(new ApiException(404, "Evento no encontrado", Map.of()), res2);
        assertThat(res2.getStatus()).isEqualTo(404);
        assertThat(api.getModel()).containsEntry("mensaje", "Evento no encontrado");

        MockHttpServletResponse res3 = new MockHttpServletResponse();
        assertThat(handler.archivoGrande(res3).getModel().get("mensaje").toString()).contains("7 MB");
        assertThat(res3.getStatus()).isEqualTo(413);
    }
}
