package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ComentarioDto;
import com.duoc.gamerzone.api.dto.ComentarioRequest;
import com.duoc.gamerzone.api.dto.CompartidoDto;
import com.duoc.gamerzone.api.dto.CompartirRequest;
import com.duoc.gamerzone.api.dto.ValoracionDto;
import com.duoc.gamerzone.api.dto.ValoracionRequest;
import com.duoc.gamerzone.api.security.Sesion;
import com.duoc.gamerzone.api.service.InteraccionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST de comentarios, valoraciones y compartidos
@RestController
public class InteraccionController {

    private final InteraccionService interaccionService;

    public InteraccionController(InteraccionService interaccionService) {
        this.interaccionService = interaccionService;
    }

    @PostMapping("/api/eventos/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioDto comentar(@PathVariable Long id, @Valid @RequestBody ComentarioRequest request, Authentication auth) {
        return interaccionService.comentar(id, auth.getName(), request.texto());
    }

    @DeleteMapping("/api/comentarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarComentario(@PathVariable Long id, Authentication auth) {
        interaccionService.eliminarComentario(id, auth.getName(), Sesion.esAdmin(auth));
    }

    @PutMapping("/api/eventos/{id}/valoracion")
    public ValoracionDto valorar(@PathVariable Long id, @Valid @RequestBody ValoracionRequest request, Authentication auth) {
        return interaccionService.valorar(id, auth.getName(), request.estrellas());
    }

    @PostMapping("/api/eventos/{id}/compartir")
    @ResponseStatus(HttpStatus.CREATED)
    public CompartidoDto compartir(@PathVariable Long id, @Valid @RequestBody CompartirRequest request, Authentication auth) {
        return interaccionService.compartir(id, auth.getName(), request.mensaje());
    }

    @GetMapping("/api/compartidos/recientes")
    public List<CompartidoDto> recientes(@RequestParam(defaultValue = "6") int limite) {
        return interaccionService.recientes(limite);
    }

    @GetMapping("/api/perfil/compartidos")
    public List<CompartidoDto> misCompartidos(Authentication auth) {
        return interaccionService.deUsuario(auth.getName());
    }
}
