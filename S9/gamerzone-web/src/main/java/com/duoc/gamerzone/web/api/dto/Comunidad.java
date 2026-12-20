package com.duoc.gamerzone.web.api.dto;

import java.util.List;

// Fotos, videos, comentarios y valoraciones de un evento
public record Comunidad(List<MediaDto> media, List<ComentarioDto> comentarios, double promedio,
                        long totalValoraciones, Integer miValoracion, long vecesCompartido) {

    public Comunidad {
        media = media == null ? List.of() : List.copyOf(media);
        comentarios = comentarios == null ? List.of() : List.copyOf(comentarios);
    }
}
