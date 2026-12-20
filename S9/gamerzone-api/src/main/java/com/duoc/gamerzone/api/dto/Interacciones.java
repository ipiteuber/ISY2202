package com.duoc.gamerzone.api.dto;

import java.util.List;

// Datos de la comunidad que se agregan al detalle de un evento
public record Interacciones(List<MediaDto> media, List<ComentarioDto> comentarios, double promedio,
                            long totalValoraciones, Integer miValoracion, long vecesCompartido) {

    public Interacciones {
        media = List.copyOf(media);
        comentarios = List.copyOf(comentarios);
    }

    public static Interacciones vacias() {
        return new Interacciones(List.of(), List.of(), 0, 0, null, 0);
    }
}
