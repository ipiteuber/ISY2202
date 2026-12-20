package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Campos del perfil que el usuario puede editar
public record PerfilUpdate(
        @NotBlank(message = "Elige un nombre de jugador")
        @Size(max = 25, message = "Máximo 25 caracteres")
        String nombreJugador,
        String avatar,
        List<String> juegos,
        Boolean notificarEmail,
        Boolean notificarNuevosEventos,
        Boolean notificarRecordatorios) {

    public PerfilUpdate {
        juegos = juegos == null ? null : Collections.unmodifiableList(new ArrayList<>(juegos));
    }
}
