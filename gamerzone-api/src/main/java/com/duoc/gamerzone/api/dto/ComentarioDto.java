package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Comentario;

import java.time.LocalDateTime;

// Comentario de un evento
public record ComentarioDto(Long id, String autor, String texto, LocalDateTime fecha) {

    public static ComentarioDto de(Comentario c) {
        return new ComentarioDto(c.getId(), c.getUsuario().getUsername(), c.getTexto(), c.getCreadoEn());
    }
}
