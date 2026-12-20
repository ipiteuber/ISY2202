package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.BannerDto;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.service.MarcaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST de la publicidad que se muestra en el sitio
@RestController
@RequestMapping("/api/banners")
public class BannerController {

    private final MarcaService marcaService;

    public BannerController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    // Publico: marcas activas de una seccion (por defecto el inicio)
    @GetMapping
    public List<BannerDto> deSeccion(@RequestParam(defaultValue = "INICIO") Seccion seccion) {
        return marcaService.enSeccion(seccion);
    }

    // Privado: marcas que estaran presentes en un evento
    @GetMapping("/evento/{id}")
    public List<BannerDto> deEvento(@PathVariable Long id) {
        return marcaService.enEvento(id);
    }
}
