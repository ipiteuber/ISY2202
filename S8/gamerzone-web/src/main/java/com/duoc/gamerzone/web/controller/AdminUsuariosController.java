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

// Gestion de usuarios y administradores (solo ADMIN)
@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuariosController {

    private static final String VOLVER = "redirect:/admin/usuarios";

    private final ApiClient apiClient;

    public AdminUsuariosController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", apiClient.usuarios());
        return "admin-usuarios";
    }

    @PostMapping("/{id}/rol")
    public String cambiarRol(@PathVariable long id, @RequestParam String rol, RedirectAttributes redirect) {
        try {
            apiClient.cambiarRol(id, rol);
            redirect.addFlashAttribute("mensaje", "Rol actualizado");
        } catch (ApiException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return VOLVER;
    }

    @PostMapping("/{id}/activo")
    public String cambiarActivo(@PathVariable long id, @RequestParam boolean activo, RedirectAttributes redirect) {
        try {
            apiClient.cambiarActivo(id, activo);
            redirect.addFlashAttribute("mensaje", activo ? "Cuenta activada" : "Cuenta desactivada");
        } catch (ApiException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return VOLVER;
    }
}
