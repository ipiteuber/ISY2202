package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Modalidad;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Datos que manda un usuario para publicar un evento
public record EventoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 2000) String descripcion,
        @NotBlank @Size(max = 60) String videojuego,
        @NotBlank @Size(max = 30) String categoria,
        @NotNull Modalidad modalidad,
        @NotBlank @Size(max = 50) String pais,
        @NotBlank @Size(max = 60) String ciudad,
        @Size(max = 150) String direccion,
        @Size(max = 255) @Pattern(regexp = "^$|^https://\\S+$", message = "El enlace debe empezar con https://")
        String enlaceAcceso,
        @NotNull @Future(message = "La fecha debe ser futura") LocalDateTime fechaHora,
        @NotBlank @Size(max = 100) String organizador,
        @NotBlank @Size(max = 1000) String requisitos,
        @NotBlank @Size(max = 1000) String inscripcion,
        @PositiveOrZero Integer cupos,
        Boolean estacionamiento,
        Boolean comida,
        Boolean alojamiento,
        @Size(max = 120) String locomocion,
        @Size(max = 10) List<@NotBlank @Size(max = 100) String> expositores,
        @Size(max = 6) List<@Pattern(regexp = "^[a-z0-9-]+\\.(svg|png|jpg)$",
                message = "Solo se permiten imágenes del sitio") String> fotos,
        Boolean destacado) {

    public EventoRequest {
        expositores = expositores == null ? null : Collections.unmodifiableList(new ArrayList<>(expositores));
        fotos = fotos == null ? null : Collections.unmodifiableList(new ArrayList<>(fotos));
    }
}
