package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Comentario;

import java.time.LocalDateTime;

// Comentario de un evento. Estado: PUBLICADO, PENDIENTE o RECHAZADO
public record ComentarioDto(Long id, String autor, String texto, LocalDateTime fecha, String estado, String motivo) {

    public static ComentarioDto de(Comentario c) {
        return new ComentarioDto(c.getId(), c.getUsuario().getUsername(), c.getTexto(), c.getCreadoEn(),
                c.getEstado().name(), c.getMotivo());
    }
}
