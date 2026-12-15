package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.TipoMedia;

// Foto o video de un evento, sin los bytes
public record MediaDto(Long id, String tipo) {

    public MediaDto(Long id, TipoMedia tipo) {
        this(id, tipo.name());
    }
}
