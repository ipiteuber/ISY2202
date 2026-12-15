package com.duoc.gamerzone.web.api.dto;

import java.time.LocalDateTime;

// Comentario en la cola de moderacion
public record ComentarioModeracionDto(Long id, Long eventoId, String evento, String autor, String texto,
                                      String estado, String motivo, LocalDateTime fecha, String moderadoPor) {
}
