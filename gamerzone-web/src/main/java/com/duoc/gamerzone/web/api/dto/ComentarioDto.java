package com.duoc.gamerzone.web.api.dto;

import java.time.LocalDateTime;

// Comentario de un evento
public record ComentarioDto(Long id, String autor, String texto, LocalDateTime fecha) {
}
