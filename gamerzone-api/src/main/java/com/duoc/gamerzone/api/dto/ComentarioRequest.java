package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Texto de un comentario nuevo
public record ComentarioRequest(
        @NotBlank(message = "Escribe un comentario")
        @Size(max = 500, message = "Máximo 500 caracteres")
        String texto) {
}
