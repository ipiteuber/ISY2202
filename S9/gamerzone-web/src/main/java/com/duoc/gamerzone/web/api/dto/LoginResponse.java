package com.duoc.gamerzone.web.api.dto;

import java.time.Instant;

// Respuesta del login de la API
public record LoginResponse(String token, String tipo, String username, String rol, Instant expiraEn,
                            String refreshToken, Instant refreshExpiraEn) {
}
