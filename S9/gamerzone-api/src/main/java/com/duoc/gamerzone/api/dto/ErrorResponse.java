package com.duoc.gamerzone.api.dto;

import java.time.Instant;
import java.util.Map;

// Formato de las respuestas de error
public record ErrorResponse(int status, String mensaje, Map<String, String> errores, Instant fecha) {

    public ErrorResponse {
        errores = Map.copyOf(errores);
    }

    public ErrorResponse(int status, String mensaje) {
        this(status, mensaje, Map.of(), Instant.now());
    }
}
