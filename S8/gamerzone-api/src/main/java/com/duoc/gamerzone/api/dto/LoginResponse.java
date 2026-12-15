package com.duoc.gamerzone.api.dto;

import java.time.Instant;

// Respuesta del login con el token JWT
public record LoginResponse(String token, String tipo, String username, String rol, Instant expiraEn) {
}
