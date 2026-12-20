package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ActivoRequest;
import com.duoc.gamerzone.api.dto.MarcaDto;
import com.duoc.gamerzone.api.service.MarcaService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST para que un administrador revise y desactive marcas (solo ADMIN)
@RestController
@RequestMapping("/api/admin/marcas")
public class AdminMarcaController {

    private final MarcaService marcaService;

    public AdminMarcaController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    @GetMapping
    public List<MarcaDto> todas() {
        return marcaService.todas();
    }

    @PutMapping("/{id}/activo")
    public MarcaDto activo(@PathVariable Long id, @Valid @RequestBody ActivoRequest request, Authentication auth) {
        return marcaService.cambiarActivo(id, request.activo(), auth.getName(), true);
    }
}
