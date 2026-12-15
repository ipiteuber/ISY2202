package com.duoc.gamerzone.web.api;

import java.util.Map;

// Se lanza cuando la API responde con un error (400, 404, 409, etc)
public class ApiException extends RuntimeException {

    private final int status;
    private final Map<String, String> errores;

    public ApiException(int status, String mensaje, Map<String, String> errores) {
        super(mensaje);
        this.status = status;
        this.errores = errores == null ? Map.of() : errores;
    }

    public int getStatus() { return status; }
    public Map<String, String> getErrores() { return errores; }
}
