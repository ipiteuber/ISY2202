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

import java.util.HashMap;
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
            Map<String, String> datos = new HashMap<>();
            datos.put("nombre", form.getNombre());
            datos.put("username", form.getUsername());
            datos.put("email", form.getEmail());
            datos.put("password", form.getPassword());
            datos.put("tipo", form.getTipo());
            if (form.esEmpresa()) {
                datos.put("empresa", form.getEmpresa().trim());
            }
            apiClient.registrar(datos);
        } catch (ApiException e) {
            // 409 = usuario o correo repetido, 400 = dato invalido
            if (e.getErrores().isEmpty()) {
                result.reject("api", e.getMessage());
            } else {
                // empresaValida viene del @AssertTrue de la API y se muestra junto al campo empresa
                e.getErrores().forEach((campo, msg) ->
                        result.rejectValue("empresaValida".equals(campo) ? "empresa" : campo, "api", msg));
            }
            return "registro";
        }

        redirect.addFlashAttribute("registrado", form.getUsername());
        return "redirect:/login";
    }
}
