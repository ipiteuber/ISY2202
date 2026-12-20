package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ActivoRequest;
import com.duoc.gamerzone.api.dto.MarcaDto;
import com.duoc.gamerzone.api.dto.MarcaRequest;
import com.duoc.gamerzone.api.service.MarcaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST de las marcas de una empresa (solo rol EMPRESA)
@RestController
@RequestMapping("/api/empresa/marcas")
public class EmpresaController {

    private final MarcaService marcaService;

    public EmpresaController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    @GetMapping
    public List<MarcaDto> mias(Authentication auth) {
        return marcaService.deEmpresa(auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MarcaDto crear(@Valid @RequestBody MarcaRequest request, Authentication auth) {
        return marcaService.crear(request, auth.getName());
    }

    @PutMapping("/{id}")
    public MarcaDto actualizar(@PathVariable Long id, @Valid @RequestBody MarcaRequest request, Authentication auth) {
        return marcaService.actualizar(id, request, auth.getName());
    }

    @PutMapping("/{id}/activo")
    public MarcaDto activo(@PathVariable Long id, @Valid @RequestBody ActivoRequest request, Authentication auth) {
        return marcaService.cambiarActivo(id, request.activo(), auth.getName(), false);
    }
}
