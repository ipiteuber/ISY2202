package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ActivoRequest;
import com.duoc.gamerzone.api.dto.RolRequest;
import com.duoc.gamerzone.api.dto.UsuarioAdminDto;
import com.duoc.gamerzone.api.service.UsuarioAdminService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST para administrar usuarios (solo ADMIN, ver SecurityConfig)
@RestController
@RequestMapping("/api/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioAdminService usuarioAdminService;

    public AdminUsuarioController(UsuarioAdminService usuarioAdminService) {
        this.usuarioAdminService = usuarioAdminService;
    }

    @GetMapping
    public List<UsuarioAdminDto> listar() {
        return usuarioAdminService.listar();
    }

    @PutMapping("/{id}/rol")
    public UsuarioAdminDto cambiarRol(@PathVariable Long id, @Valid @RequestBody RolRequest request, Authentication auth) {
        return usuarioAdminService.cambiarRol(id, request.rol(), auth.getName());
    }

    @PutMapping("/{id}/activo")
    public UsuarioAdminDto cambiarActivo(@PathVariable Long id, @Valid @RequestBody ActivoRequest request,
                                         Authentication auth) {
        return usuarioAdminService.cambiarActivo(id, request.activo(), auth.getName());
    }
}
