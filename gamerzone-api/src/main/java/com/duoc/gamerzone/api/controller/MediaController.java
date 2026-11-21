package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.MediaDto;
import com.duoc.gamerzone.api.model.Media;
import com.duoc.gamerzone.api.security.Sesion;
import com.duoc.gamerzone.api.service.MediaService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;

// Controlador REST de fotos y videos de los eventos
@RestController
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping(value = "/api/eventos/{id}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaDto subir(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo, Authentication auth) {
        return mediaService.subir(id, archivo, auth.getName(), Sesion.esAdmin(auth));
    }

    @GetMapping("/api/media/{id}")
    public ResponseEntity<byte[]> ver(@PathVariable Long id) {
        Media media = mediaService.obtener(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(media.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename("media-" + id).build().toString())
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePrivate())
                .body(media.getDatos());
    }

    @DeleteMapping("/api/media/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication auth) {
        mediaService.eliminar(id, auth.getName(), Sesion.esAdmin(auth));
    }
}
