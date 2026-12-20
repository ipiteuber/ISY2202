package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;

// Fotos, videos, comentarios, valoraciones y compartidos de un evento
@Controller
public class ComunidadController {

    private static final String DETALLE = "redirect:/evento/";

    private final ApiClient apiClient;

    public ComunidadController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    // Las fotos y videos pasan por el sitio para no exponer la API al navegador
    @GetMapping("/media/{id}")
    public ResponseEntity<Resource> media(@PathVariable long id) {
        ResponseEntity<byte[]> archivo = apiClient.media(id);
        MediaType tipo = archivo.getHeaders().getContentType();
        return ResponseEntity.ok()
                .contentType(tipo == null ? MediaType.APPLICATION_OCTET_STREAM : tipo)
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePrivate())
                .body(new ByteArrayResource(archivo.getBody() == null ? new byte[0] : archivo.getBody()));
    }

    @PostMapping("/evento/{id}/media")
    public String subirMedia(@PathVariable long id, @RequestParam("archivo") MultipartFile archivo,
                             RedirectAttributes redirect) {
        return accion(id, redirect, "Archivo agregado al evento", () -> {
            if (archivo.isEmpty()) {
                throw new ApiException(400, "Selecciona una foto o un video", Map.of());
            }
            try {
                apiClient.subirMedia(id, archivo.getBytes());
            } catch (IOException e) {
                throw new ApiException(400, "No se pudo leer el archivo", Map.of());
            }
        });
    }

    @PostMapping("/evento/{id}/media/{mediaId}/eliminar")
    public String eliminarMedia(@PathVariable long id, @PathVariable long mediaId, RedirectAttributes redirect) {
        return accion(id, redirect, "Archivo eliminado", () -> apiClient.eliminarMedia(mediaId));
    }

    @PostMapping("/evento/{id}/comentarios")
    public String comentar(@PathVariable long id, @RequestParam(defaultValue = "") String texto,
                           RedirectAttributes redirect) {
        try {
            var comentario = apiClient.comentar(id, texto);
            if (comentario != null && comentario.pendiente()) {
                redirect.addFlashAttribute("aviso", "Tu comentario quedó en revisión (" + comentario.motivo().toLowerCase(Locale.ROOT)
                        + "). Un administrador lo revisará antes de publicarlo.");
            } else {
                redirect.addFlashAttribute("mensaje", "Comentario publicado");
            }
        } catch (ApiException e) {
            redirect.addFlashAttribute("error", detalle(e));
        }
        return DETALLE + id;
    }

    @PostMapping("/evento/{id}/comentarios/{comentarioId}/eliminar")
    public String eliminarComentario(@PathVariable long id, @PathVariable long comentarioId,
                                     RedirectAttributes redirect) {
        return accion(id, redirect, "Comentario eliminado", () -> apiClient.eliminarComentario(comentarioId));
    }

    @PostMapping("/evento/{id}/valorar")
    public String valorar(@PathVariable long id, @RequestParam(required = false) Integer estrellas,
                          RedirectAttributes redirect) {
        return accion(id, redirect, "Gracias por tu valoración", () -> apiClient.valorar(id, estrellas));
    }

    @PostMapping("/evento/{id}/compartir")
    public String compartir(@PathVariable long id, @RequestParam(defaultValue = "") String mensaje,
                            RedirectAttributes redirect) {
        return accion(id, redirect, "Compartiste el evento con la comunidad", () -> apiClient.compartir(id, mensaje));
    }

    // Si la API rechaza la accion se muestra su mensaje en el detalle
    private String accion(long id, RedirectAttributes redirect, String ok, Runnable llamada) {
        try {
            llamada.run();
            redirect.addFlashAttribute("mensaje", ok);
        } catch (ApiException e) {
            redirect.addFlashAttribute("error", detalle(e));
        }
        return DETALLE + id;
    }

    private static String detalle(ApiException e) {
        return e.getErrores().isEmpty() ? e.getMessage() : String.join(". ", e.getErrores().values());
    }
}
