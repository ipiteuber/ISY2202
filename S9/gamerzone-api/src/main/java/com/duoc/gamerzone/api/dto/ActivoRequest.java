package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.NotNull;

// Activar o desactivar una cuenta o una marca
public record ActivoRequest(@NotNull(message = "Indica si queda activo") Boolean activo) {
}
