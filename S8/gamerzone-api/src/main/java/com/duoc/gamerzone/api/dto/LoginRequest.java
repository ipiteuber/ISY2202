package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.NotBlank;

// Datos que llegan al login
public record LoginRequest(
        @NotBlank(message = "Ingresa el usuario") String username,
        @NotBlank(message = "Ingresa la contraseña") String password) {
}
