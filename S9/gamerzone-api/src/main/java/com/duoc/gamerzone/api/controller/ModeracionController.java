package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ComentarioModeracionDto;
import com.duoc.gamerzone.api.dto.ModeracionRequest;
import com.duoc.gamerzone.api.model.EstadoComentario;
import com.duoc.gamerzone.api.service.ModeracionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST de moderacion de comentarios (solo ADMIN, ver SecurityConfig)
@RestController
@RequestMapping("/api/admin/comentarios")
public class ModeracionController {

    private final ModeracionService moderacionService;

    public ModeracionController(ModeracionService moderacionService) {
        this.moderacionService = moderacionService;
    }

    @GetMapping
    public List<ComentarioModeracionDto> listar(@RequestParam(defaultValue = "PENDIENTE") EstadoComentario estado) {
        return moderacionService.listar(estado);
    }

    @PutMapping("/{id}/estado")
    public ComentarioModeracionDto moderar(@PathVariable Long id, @Valid @RequestBody ModeracionRequest request,
                                           Authentication auth) {
        return moderacionService.moderar(id, request.estado(), auth.getName());
    }
}
