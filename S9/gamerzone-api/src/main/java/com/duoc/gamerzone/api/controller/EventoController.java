package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.EventoDetalle;
import com.duoc.gamerzone.api.dto.EventoRequest;
import com.duoc.gamerzone.api.dto.EventoResumen;
import com.duoc.gamerzone.api.dto.FiltrosDto;
import com.duoc.gamerzone.api.model.Modalidad;
import com.duoc.gamerzone.api.security.Sesion;
import com.duoc.gamerzone.api.service.EventoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

// Controlador REST de eventos
@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @GetMapping("/recientes")
    public List<EventoResumen> recientes(@RequestParam(defaultValue = "4") int limite) {
        return eventoService.recientes(limite);
    }

    @GetMapping("/populares")
    public List<EventoResumen> populares(@RequestParam(defaultValue = "4") int limite) {
        return eventoService.populares(limite);
    }

    @GetMapping("/buscar")
    public List<EventoResumen> buscar(@RequestParam(required = false) String nombre,
                                      @RequestParam(required = false) String videojuego,
                                      @RequestParam(required = false) String categoria,
                                      @RequestParam(required = false) String pais,
                                      @RequestParam(required = false) String ciudad,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                      @RequestParam(required = false) Modalidad modalidad) {
        return eventoService.buscar(nombre, videojuego, categoria, pais, ciudad, desde, modalidad);
    }

    @GetMapping("/filtros")
    public FiltrosDto filtros() {
        return eventoService.filtros();
    }

    @GetMapping("/{id}")
    public EventoDetalle detalle(@PathVariable Long id, Authentication auth) {
        return eventoService.detalle(id, auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventoDetalle crear(@Valid @RequestBody EventoRequest request, Authentication auth) {
        return eventoService.crear(request, auth.getName(), Sesion.esAdmin(auth));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication auth) {
        eventoService.eliminar(id, auth.getName(), Sesion.esAdmin(auth));
    }
}
