package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.dto.PerfilDto;
import com.duoc.gamerzone.web.model.Perfil;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Controlador del perfil gamer
@Controller
public class PerfilController {

    private final ApiClient apiClient;

    public PerfilController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping("/perfil")
    public String verPerfil(Model model) {
        model.addAttribute("perfil", Perfil.de(apiClient.perfil()));
        cargarOpciones(model);
        return "perfil";
    }

    @PostMapping("/perfil")
    public String guardarPerfil(@Valid @ModelAttribute("perfil") Perfil datos, BindingResult result,
                                Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            Map<String, Object> body = new HashMap<>();
            body.put("nombreJugador", datos.getNombreJugador());
            body.put("avatar", datos.getAvatar());
            body.put("juegos", datos.getJuegos());
            body.put("notificarEmail", datos.isNotificarEmail());
            body.put("notificarNuevosEventos", datos.isNotificarNuevosEventos());
            body.put("notificarRecordatorios", datos.isNotificarRecordatorios());
            try {
                apiClient.actualizarPerfil(body);
                redirect.addFlashAttribute("guardado", true);
                return "redirect:/perfil";
            } catch (ApiException e) {
                result.reject("api", e.getMessage());
            }
        }
        // Nombre y correo se vuelven a pedir a la API para mostrarlos
        PerfilDto actual = apiClient.perfil();
        datos.setNombre(actual.nombre());
        datos.setEmail(actual.email());
        cargarOpciones(model);
        return "perfil";
    }

    private void cargarOpciones(Model model) {
        Map<String, List<String>> opciones = apiClient.opcionesPerfil();
        model.addAttribute("juegosDisponibles", opciones.get("juegos"));
        model.addAttribute("avatares", opciones.get("avatares"));
        model.addAttribute("compartidos", apiClient.misCompartidos());
    }
}
