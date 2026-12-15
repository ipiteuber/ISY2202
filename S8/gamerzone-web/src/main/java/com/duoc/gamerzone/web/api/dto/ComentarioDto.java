package com.duoc.gamerzone.web.api.dto;

import java.time.LocalDateTime;

// Comentario de un evento. Estado: PUBLICADO, PENDIENTE o RECHAZADO
public record ComentarioDto(Long id, String autor, String texto, LocalDateTime fecha, String estado, String motivo) {

    public boolean pendiente() {
        return "PENDIENTE".equals(estado);
    }

    public boolean rechazado() {
        return "RECHAZADO".equals(estado);
    }
}
