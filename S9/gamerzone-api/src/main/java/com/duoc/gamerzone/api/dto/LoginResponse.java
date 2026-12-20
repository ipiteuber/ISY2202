package com.duoc.gamerzone.api.dto;

import java.time.Instant;

// Respuesta del login y de la renovacion: token de acceso corto y refresh token para renovarlo
public record LoginResponse(String token, String tipo, String username, String rol, Instant expiraEn,
                            String refreshToken, Instant refreshExpiraEn) {
}
