package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.model.RegistroForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

// Controlador del registro de usuarios
@Controller
public class RegistroController {

    private final ApiClient apiClient;

    public RegistroController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping("/registro")
    public String formulario(Model model) {
        model.addAttribute("registro", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registro") RegistroForm form, BindingResult result,
                            RedirectAttributes redirect) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmarPassword())) {
            result.rejectValue("confirmarPassword", "distinta", "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            return "registro";
        }

        try {
            apiClient.registrar(Map.of(
                    "nombre", form.getNombre(),
                    "username", form.getUsername(),
                    "email", form.getEmail(),
                    "password", form.getPassword()));
        } catch (ApiException e) {
            // 409 = usuario o correo repetido, 400 = dato invalido
            if (e.getErrores().isEmpty()) {
                result.reject("api", e.getMessage());
            } else {
                e.getErrores().forEach((campo, msg) -> result.rejectValue(campo, "api", msg));
            }
            return "registro";
        }

        redirect.addFlashAttribute("registrado", form.getUsername());
        return "redirect:/login";
    }
}
