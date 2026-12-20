package com.duoc.gamerzone.api.controller;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;

class ErroresHandlerTest {

    private final ErroresHandler handler = new ErroresHandler();

    @SuppressWarnings("unused")
    private void metodoConParametro(String texto) {
        // Solo para construir el MethodParameter de la excepcion
    }

    @Test
    void erroresDeValidacionVanPorCampo() throws Exception {
        var resultado = new BeanPropertyBindingResult(new Object(), "comentario");
        resultado.addError(new FieldError("comentario", "texto", "Escribe un comentario"));
        resultado.addError(new FieldError("comentario", "texto", "Máximo 500 caracteres"));
        var parametro = new MethodParameter(getClass().getDeclaredMethod("metodoConParametro", String.class), 0);
        var r = handler.validacion(new MethodArgumentNotValidException(parametro, resultado));
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(r.getBody().errores()).containsEntry("texto", "Escribe un comentario").hasSize(1);
    }

    @Test
    void respuestasDeErrorSinDetallesInternos() {
        assertThat(handler.credenciales().getBody().mensaje()).isEqualTo("Usuario o contraseña incorrectos");
        assertThat(handler.cuentaDesactivada().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(handler.conEstado(new ResponseStatusException(HttpStatus.CONFLICT, "Repetido")).getBody().status())
                .isEqualTo(409);
        assertThat(handler.malFormado().getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(handler.noExiste().getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(handler.metodo().getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
        assertThat(handler.tipoNoSoportado().getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        assertThat(handler.tipoNoAceptado().getStatusCode()).isEqualTo(HttpStatus.NOT_ACCEPTABLE);
        assertThat(handler.archivoGrande().getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        var interno = handler.inesperado(new IllegalStateException("detalle interno secreto"));
        assertThat(interno.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(interno.getBody().mensaje()).doesNotContain("secreto");
    }
}
