package com.duoc.gamerzone.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorResponseTest {

    @Test
    void constructorCortoSinErroresPorCampo() {
        ErrorResponse e = new ErrorResponse(404, "No encontrado");
        assertThat(e.status()).isEqualTo(404);
        assertThat(e.mensaje()).isEqualTo("No encontrado");
        assertThat(e.errores()).isEmpty();
        assertThat(e.fecha()).isNotNull();
    }
}
