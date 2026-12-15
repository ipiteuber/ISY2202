package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Moderacion de comentarios (solo ADMIN)
@Controller
@RequestMapping("/admin/comentarios")
public class ModeracionController {

    private static final List<String> ESTADOS = List.of("PENDIENTE", "PUBLICADO", "RECHAZADO");

    private final ApiClient apiClient;

    public ModeracionController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "PENDIENTE") String estado, Model model) {
        String filtro = ESTADOS.contains(estado) ? estado : "PENDIENTE";
        model.addAttribute("estado", filtro);
        model.addAttribute("comentarios", apiClient.comentariosModeracion(filtro));
        return "admin-comentarios";
    }

    @PostMapping("/{id}/aprobar")
    public String aprobar(@PathVariable long id, RedirectAttributes redirect) {
        return moderar(id, "PUBLICADO", "Comentario publicado", redirect);
    }

    @PostMapping("/{id}/rechazar")
    public String rechazar(@PathVariable long id, RedirectAttributes redirect) {
        return moderar(id, "RECHAZADO", "Comentario rechazado", redirect);
    }

    private String moderar(long id, String estado, String ok, RedirectAttributes redirect) {
        try {
            apiClient.moderarComentario(id, estado);
            redirect.addFlashAttribute("mensaje", ok);
        } catch (ApiException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/comentarios";
    }
}
