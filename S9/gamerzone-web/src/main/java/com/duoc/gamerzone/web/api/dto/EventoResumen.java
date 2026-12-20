package com.duoc.gamerzone.web.api.dto;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Locale;

// Resumen de un evento para las tarjetas
public record EventoResumen(Long id, String nombre, String videojuego, String categoria, String modalidad,
                            String pais, String ciudad, LocalDateTime fechaHora, String portada, boolean destacado) {

    // Categoria sin tildes ni espacios para usarla como clase css
    public String claseCategoria() {
        return Normalizer.normalize(categoria, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace(' ', '-');
    }

    public boolean online() {
        return "ONLINE".equals(modalidad);
    }
}
