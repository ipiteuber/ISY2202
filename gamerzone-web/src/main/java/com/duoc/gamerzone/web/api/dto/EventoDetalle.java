package com.duoc.gamerzone.web.api.dto;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;

// Detalle de un evento que devuelve la API
public record EventoDetalle(Long id, String nombre, String descripcion, String videojuego, String categoria,
                            String modalidad, String pais, String ciudad, String direccion, String enlaceAcceso,
                            LocalDateTime fechaHora, String organizador, String requisitos, String inscripcion,
                            Integer cupos, boolean estacionamiento, boolean comida, boolean alojamiento,
                            String locomocion, List<String> expositores, List<String> fotos, int visitas,
                            String autor, Comunidad comunidad) {

    public String claseCategoria() {
        return Normalizer.normalize(categoria, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replace(' ', '-');
    }

    public boolean online() {
        return "ONLINE".equals(modalidad);
    }
}
