package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Evento;

import java.time.LocalDateTime;
import java.util.List;

// Detalle completo de un evento
public record EventoDetalle(Long id, String nombre, String descripcion, String videojuego, String categoria,
                            String modalidad, String pais, String ciudad, String direccion, String enlaceAcceso,
                            LocalDateTime fechaHora, String organizador, String requisitos, String inscripcion,
                            Integer cupos, boolean estacionamiento, boolean comida, boolean alojamiento,
                            String locomocion, List<String> expositores, List<String> fotos, int visitas,
                            String autor, Interacciones comunidad) {

    public EventoDetalle {
        expositores = List.copyOf(expositores);
        fotos = List.copyOf(fotos);
    }

    public static EventoDetalle de(Evento e, Interacciones comunidad) {
        return new EventoDetalle(e.getId(), e.getNombre(), e.getDescripcion(), e.getVideojuego(), e.getCategoria(),
                e.getModalidad().name(), e.getPais(), e.getCiudad(), e.getDireccion(), e.getEnlaceAcceso(),
                e.getFechaHora(), e.getOrganizador(), e.getRequisitos(), e.getInscripcion(), e.getCupos(),
                e.isEstacionamiento(), e.isComida(), e.isAlojamiento(), e.getLocomocion(),
                List.copyOf(e.getExpositores()), List.copyOf(e.getFotos()), e.getVisitas(),
                e.getAutor().getUsername(), comunidad);
    }
}
