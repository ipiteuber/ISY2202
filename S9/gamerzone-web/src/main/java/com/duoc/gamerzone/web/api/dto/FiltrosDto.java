package com.duoc.gamerzone.web.api.dto;

import java.util.List;

// Opciones de los filtros del buscador
public record FiltrosDto(List<String> categorias, List<String> videojuegos, List<String> paises,
                         List<String> ciudades, List<String> modalidades) {

    public FiltrosDto {
        categorias = categorias == null ? List.of() : List.copyOf(categorias);
        videojuegos = videojuegos == null ? List.of() : List.copyOf(videojuegos);
        paises = paises == null ? List.of() : List.copyOf(paises);
        ciudades = ciudades == null ? List.of() : List.copyOf(ciudades);
        modalidades = modalidades == null ? List.of() : List.copyOf(modalidades);
    }
}
