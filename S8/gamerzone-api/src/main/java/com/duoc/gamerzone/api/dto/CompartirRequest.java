package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.Size;

// Mensaje opcional al compartir un evento
public record CompartirRequest(@Size(max = 140, message = "Máximo 140 caracteres") String mensaje) {
}
