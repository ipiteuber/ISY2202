package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Usuario;

import java.util.List;

// Datos del perfil del usuario
public record PerfilDto(String username, String nombre, String email, String rol, String nombreJugador,
                        String avatar, List<String> juegos, boolean notificarEmail,
                        boolean notificarNuevosEventos, boolean notificarRecordatorios) {

    public PerfilDto {
        juegos = List.copyOf(juegos);
    }

    public static PerfilDto de(Usuario u) {
        return new PerfilDto(u.getUsername(), u.getNombre(), u.getEmail(), u.getRol().name(), u.getNombreJugador(),
                u.getAvatar(), List.copyOf(u.getJuegos()), u.isNotificarEmail(), u.isNotificarNuevosEventos(),
                u.isNotificarRecordatorios());
    }
}
