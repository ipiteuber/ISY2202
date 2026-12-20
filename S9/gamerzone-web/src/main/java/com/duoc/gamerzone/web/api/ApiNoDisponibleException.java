package com.duoc.gamerzone.web.api;

// Se lanza cuando la API no responde
public class ApiNoDisponibleException extends RuntimeException {

    public ApiNoDisponibleException(Throwable causa) {
        super("No se pudo conectar con la API", causa);
    }
}
