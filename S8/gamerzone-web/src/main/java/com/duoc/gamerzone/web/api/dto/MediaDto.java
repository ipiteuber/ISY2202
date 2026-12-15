package com.duoc.gamerzone.web.api.dto;

// Foto o video subido a un evento
public record MediaDto(Long id, String tipo) {

    public boolean video() {
        return "VIDEO".equals(tipo);
    }
}
