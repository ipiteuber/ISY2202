package com.duoc.gamerzone.web.api.dto;

import java.util.List;

// Opciones de los filtros del buscador
public record FiltrosDto(List<String> categorias, List<String> videojuegos, List<String> paises,
                         List<String> ciudades, List<String> modalidades) {
}
