package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.EstadoComentario;
import jakarta.validation.constraints.NotNull;

// Decision del administrador sobre un comentario
public record ModeracionRequest(@NotNull(message = "Indica el nuevo estado") EstadoComentario estado) {
}
