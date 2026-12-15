package com.duoc.gamerzone.web.api.dto;

import java.util.List;

// Fotos, videos, comentarios y valoraciones de un evento
public record Comunidad(List<MediaDto> media, List<ComentarioDto> comentarios, double promedio,
                        long totalValoraciones, Integer miValoracion, long vecesCompartido) {
}
