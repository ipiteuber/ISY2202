package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.NotNull;

// Activar o desactivar una cuenta
public record ActivoRequest(@NotNull(message = "Indica si la cuenta queda activa") Boolean activo) {
}
