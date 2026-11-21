package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.PerfilDto;
import com.duoc.gamerzone.api.dto.PerfilUpdate;
import com.duoc.gamerzone.api.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// Controlador REST del perfil. El usuario se saca del token, no de la URL
@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public PerfilDto miPerfil(Authentication auth) {
        return perfilService.obtener(auth.getName());
    }

    @PutMapping
    public PerfilDto actualizar(Authentication auth, @Valid @RequestBody PerfilUpdate datos) {
        return perfilService.actualizar(auth.getName(), datos);
    }

    @GetMapping("/opciones")
    public Map<String, List<String>> opciones() {
        return Map.of("juegos", PerfilService.JUEGOS, "avatares", PerfilService.AVATARES);
    }
}
