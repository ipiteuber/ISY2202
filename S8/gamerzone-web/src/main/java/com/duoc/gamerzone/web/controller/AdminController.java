package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

// Controlador del panel de administracion (solo ADMIN)
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ApiClient apiClient;

    public AdminController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping
    public String panel(Model model) {
        model.addAttribute("eventos", apiClient.buscar(Map.of()));
        return "admin";
    }

    @PostMapping("/eventos/{id}/eliminar")
    public String eliminar(@PathVariable long id, RedirectAttributes redirect) {
        apiClient.eliminarEvento(id);
        redirect.addFlashAttribute("mensaje", "Evento eliminado");
        return "redirect:/admin";
    }
}
