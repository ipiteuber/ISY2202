package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Seccion;

import java.util.Comparator;
import java.util.List;

// Marca vista por su empresa o por un administrador
public record MarcaDto(Long id, String marca, String slogan, String color, boolean activo, String empresa,
                       List<String> secciones, List<EventoRef> eventos) {

    public record EventoRef(Long id, String nombre) {
    }

    public MarcaDto {
        secciones = List.copyOf(secciones);
        eventos = List.copyOf(eventos);
    }

    public static MarcaDto de(Banner b) {
        String empresa = b.getEmpresa() == null ? "GamerZone" : b.getEmpresa().nombreComercial();
        List<String> secciones = b.getSecciones().stream().sorted().map(Seccion::name).toList();
        List<EventoRef> eventos = b.getEventos().stream()
                .sorted(Comparator.comparing(Evento::getId))
                .map(e -> new EventoRef(e.getId(), e.getNombre()))
                .toList();
        return new MarcaDto(b.getId(), b.getMarca(), b.getSlogan(), b.getColor(), b.isActivo(), empresa,
                secciones, eventos);
    }
}
