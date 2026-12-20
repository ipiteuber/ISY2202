package com.duoc.gamerzone.api.dto;

import java.util.List;

// Opciones para los select del buscador
public record FiltrosDto(List<String> categorias, List<String> videojuegos, List<String> paises,
                         List<String> ciudades, List<String> modalidades) {

    public FiltrosDto {
        categorias = List.copyOf(categorias);
        videojuegos = List.copyOf(videojuegos);
        paises = List.copyOf(paises);
        ciudades = List.copyOf(ciudades);
        modalidades = List.copyOf(modalidades);
    }
}
