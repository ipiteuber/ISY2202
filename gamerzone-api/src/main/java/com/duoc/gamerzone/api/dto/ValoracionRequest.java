package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Valoracion de 1 a 5 estrellas
public record ValoracionRequest(
        @NotNull(message = "Elige de 1 a 5 estrellas")
        @Min(value = 1, message = "Elige de 1 a 5 estrellas")
        @Max(value = 5, message = "Elige de 1 a 5 estrellas")
        Integer estrellas) {
}
