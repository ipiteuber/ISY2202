package com.duoc.gamerzone.web.api;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionTest {

    @Test
    void guardaEstadoMensajeYErrores() {
        ApiException e = new ApiException(400, "Datos inválidos", Map.of("texto", "Obligatorio"));
        assertThat(e.getStatus()).isEqualTo(400);
        assertThat(e.getMessage()).isEqualTo("Datos inválidos");
        assertThat(e.getErrores()).containsEntry("texto", "Obligatorio");
        assertThat(new ApiException(500, "x", null).getErrores()).isEmpty();
    }
}
