package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Comentario;

import java.time.LocalDateTime;

// Comentario con los datos que necesita el administrador para moderarlo
public record ComentarioModeracionDto(Long id, Long eventoId, String evento, String autor, String texto,
                                      String estado, String motivo, LocalDateTime fecha, String moderadoPor) {

    public static ComentarioModeracionDto de(Comentario c) {
        return new ComentarioModeracionDto(c.getId(), c.getEvento().getId(), c.getEvento().getNombre(),
                c.getUsuario().getUsername(), c.getTexto(), c.getEstado().name(), c.getMotivo(),
                c.getCreadoEn(), c.getModeradoPor());
    }
}
