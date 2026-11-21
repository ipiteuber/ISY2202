package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Compartido;

import java.time.LocalDateTime;

// Evento compartido por un usuario
public record CompartidoDto(Long eventoId, String evento, String usuario, String mensaje, LocalDateTime fecha) {

    public static CompartidoDto de(Compartido c) {
        return new CompartidoDto(c.getEvento().getId(), c.getEvento().getNombre(), c.getUsuario().getUsername(),
                c.getMensaje(), c.getCompartidoEn());
    }
}
