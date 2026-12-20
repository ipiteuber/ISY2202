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

// El ADMIN ve la publicidad de todas las empresas y puede bajar cualquier marca
@Controller
@RequestMapping("/admin/marcas")
public class AdminMarcasController {

    private final ApiClient apiClient;

    public AdminMarcasController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("marcas", apiClient.todasLasMarcas());
        return "admin-marcas";
    }

    @PostMapping("/{id}/activo")
    public String activo(@PathVariable long id, @RequestParam boolean activo, RedirectAttributes redirect) {
        try {
            apiClient.activarMarcaAdmin(id, activo);
            redirect.addFlashAttribute("mensaje", activo ? "Marca activada" : "Marca desactivada");
        } catch (ApiException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/marcas";
    }
}
