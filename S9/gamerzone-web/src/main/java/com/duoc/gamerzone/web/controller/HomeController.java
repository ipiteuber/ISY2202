package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Controlador de la pagina de inicio
@Controller
public class HomeController {

    private final ApiClient apiClient;

    public HomeController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model, Authentication auth) {
        model.addAttribute("recientes", apiClient.recientes(4));
        // Lo que comparte la comunidad solo se muestra con sesion iniciada
        if (auth != null && !(auth instanceof AnonymousAuthenticationToken)) {
            model.addAttribute("compartidos", apiClient.compartidosRecientes(6));
        }
        model.addAttribute("populares", apiClient.populares(4));
        model.addAttribute("banners", apiClient.banners("INICIO"));
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
