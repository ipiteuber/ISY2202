package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Refresh token para renovar la sesion o cerrarla
public record RenovarRequest(@NotBlank(message = "Falta el refresh token") @Size(max = 100) String refreshToken) {
}
