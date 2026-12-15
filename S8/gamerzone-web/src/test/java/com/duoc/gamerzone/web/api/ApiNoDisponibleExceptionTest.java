package com.duoc.gamerzone.web.api;

import org.junit.jupiter.api.Test;

import java.net.ConnectException;

import static org.assertj.core.api.Assertions.assertThat;

class ApiNoDisponibleExceptionTest {

    @Test
    void conservaLaCausa() {
        ConnectException causa = new ConnectException("rechazada");
        ApiNoDisponibleException e = new ApiNoDisponibleException(causa);
        assertThat(e.getCause()).isSameAs(causa);
        assertThat(e.getMessage()).isEqualTo("No se pudo conectar con la API");
    }
}
