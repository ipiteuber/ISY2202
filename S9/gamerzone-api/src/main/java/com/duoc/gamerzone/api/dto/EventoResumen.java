package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Evento;

import java.time.LocalDateTime;

// Resumen de un evento para las tarjetas del inicio y la busqueda
public record EventoResumen(Long id, String nombre, String videojuego, String categoria, String modalidad,
                            String pais, String ciudad, LocalDateTime fechaHora, String portada, boolean destacado) {

    public static EventoResumen de(Evento e) {
        return new EventoResumen(e.getId(), e.getNombre(), e.getVideojuego(), e.getCategoria(),
                e.getModalidad().name(), e.getPais(), e.getCiudad(), e.getFechaHora(),
                e.getFotos().isEmpty() ? null : e.getFotos().get(0), e.isDestacado());
    }
}
