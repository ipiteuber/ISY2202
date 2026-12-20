package com.duoc.gamerzone.web.api.dto;

import java.util.List;

// Perfil que devuelve la API
public record PerfilDto(String username, String nombre, String email, String rol, String nombreJugador,
                        String avatar, List<String> juegos, boolean notificarEmail,
                        boolean notificarNuevosEventos, boolean notificarRecordatorios) {

    public PerfilDto {
        juegos = juegos == null ? List.of() : List.copyOf(juegos);
    }
}
