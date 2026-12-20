package com.duoc.gamerzone.api.security;

import org.springframework.security.core.Authentication;

// Utilidades sobre el usuario autenticado
public final class Sesion {

    private Sesion() {
    }

    public static boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
