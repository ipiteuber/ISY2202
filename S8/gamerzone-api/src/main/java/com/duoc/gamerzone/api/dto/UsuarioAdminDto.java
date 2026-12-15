package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Usuario;

import java.time.LocalDateTime;

// Usuario visto desde la administracion. Nunca incluye la contrasena
public record UsuarioAdminDto(Long id, String username, String nombre, String email, String rol,
                              boolean activo, LocalDateTime creadoEn) {

    public static UsuarioAdminDto de(Usuario u) {
        return new UsuarioAdminDto(u.getId(), u.getUsername(), u.getNombre(), u.getEmail(), u.getRol().name(),
                u.isActivo(), u.getCreadoEn());
    }
}
