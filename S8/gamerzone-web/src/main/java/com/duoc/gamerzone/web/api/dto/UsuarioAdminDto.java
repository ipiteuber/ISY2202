package com.duoc.gamerzone.web.api.dto;

import java.time.LocalDateTime;

// Usuario visto desde la administracion
public record UsuarioAdminDto(Long id, String username, String nombre, String email, String rol,
                              boolean activo, LocalDateTime creadoEn) {

    public boolean admin() {
        return "ADMIN".equals(rol);
    }
}
