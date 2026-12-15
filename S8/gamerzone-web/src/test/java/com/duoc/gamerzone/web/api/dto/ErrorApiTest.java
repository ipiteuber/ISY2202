package com.duoc.gamerzone.web.api.dto;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorApiTest {

    @Test
    void guardaErroresPorCampo() {
        ErrorApi e = new ErrorApi(400, "Datos inválidos", Map.of("texto", "Obligatorio"));
        assertThat(e.status()).isEqualTo(400);
        assertThat(e.errores()).containsKey("texto");
    }
}
