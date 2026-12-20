package com.duoc.gamerzone.web.api.dto;

import java.util.List;

// Marca de una empresa con sus secciones y eventos
public record MarcaDto(Long id, String marca, String slogan, String color, boolean activo, String empresa,
                       List<String> secciones, List<EventoRef> eventos) {

    public record EventoRef(Long id, String nombre) {
    }

    public MarcaDto {
        secciones = secciones == null ? List.of() : List.copyOf(secciones);
        eventos = eventos == null ? List.of() : List.copyOf(eventos);
    }

    public List<Long> idsEventos() {
        return eventos.stream().map(EventoRef::id).toList();
    }
}
