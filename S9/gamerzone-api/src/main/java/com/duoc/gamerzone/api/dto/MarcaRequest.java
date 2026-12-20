package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Seccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

// Datos de una marca que crea o edita una empresa
public record MarcaRequest(
        @NotBlank(message = "Ingresa el nombre de la marca")
        @Size(max = 40, message = "La marca no puede superar 40 caracteres")
        String marca,

        @NotBlank(message = "Ingresa el slogan")
        @Size(max = 120, message = "El slogan no puede superar 120 caracteres")
        String slogan,

        @NotBlank(message = "Elige un color")
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "El color debe tener el formato #RRGGBB")
        String color,

        @NotEmpty(message = "Elige al menos una sección donde mostrar la publicidad")
        Set<Seccion> secciones,

        @Size(max = 20, message = "Puedes elegir hasta 20 eventos")
        List<Long> eventos) {

    public MarcaRequest {
        secciones = secciones == null ? Set.of() : Set.copyOf(secciones);
        eventos = eventos == null ? List.of() : List.copyOf(eventos);
    }
}
