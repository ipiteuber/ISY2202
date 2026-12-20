package com.duoc.gamerzone.web.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

// Error que devuelve la API
@JsonIgnoreProperties(ignoreUnknown = true)
public record ErrorApi(int status, String mensaje, Map<String, String> errores) {

    public ErrorApi {
        errores = errores == null ? Map.of() : Map.copyOf(errores);
    }
}
