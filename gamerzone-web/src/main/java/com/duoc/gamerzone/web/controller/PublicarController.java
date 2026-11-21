package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.dto.EventoDetalle;
import com.duoc.gamerzone.web.model.EventoForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// Controlador para que un usuario con sesion publique eventos
@Controller
@RequestMapping("/publicar")
public class PublicarController {

    private static final String VISTA = "publicar";
    private static final Set<String> CAMPOS_API = Set.of("nombre", "descripcion", "videojuego", "categoria",
            "modalidad", "pais", "ciudad", "direccion", "enlaceAcceso", "fechaHora", "organizador",
            "requisitos", "inscripcion", "cupos", "destacado");

    private final ApiClient apiClient;

    public PublicarController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("form", new EventoForm());
        return VISTA;
    }

    @PostMapping
    public String publicar(@Valid @ModelAttribute("form") EventoForm form, BindingResult result,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return VISTA;
        }
        try {
            EventoDetalle creado = apiClient.crearEvento(aMapa(form));
            redirect.addFlashAttribute("mensaje", "Evento publicado: " + creado.nombre());
            return "redirect:/evento/" + creado.id();
        } catch (ApiException e) {
            // Los errores de validacion de la API se muestran en su campo
            e.getErrores().forEach((campo, msg) -> {
                if (CAMPOS_API.contains(campo)) result.rejectValue(campo, "api", msg);
                else result.reject("api", msg);
            });
            if (e.getErrores().isEmpty()) result.reject("api", e.getMessage());
            return VISTA;
        }
    }

    private Map<String, Object> aMapa(EventoForm f) {
        Map<String, Object> m = new HashMap<>();
        m.put("nombre", f.getNombre());
        m.put("descripcion", f.getDescripcion());
        m.put("videojuego", f.getVideojuego());
        m.put("categoria", f.getCategoria());
        m.put("modalidad", f.getModalidad());
        m.put("pais", f.getPais());
        m.put("ciudad", f.getCiudad());
        m.put("direccion", f.getDireccion());
        m.put("enlaceAcceso", f.getEnlaceAcceso());
        m.put("fechaHora", f.getFechaHora().toString());
        m.put("organizador", f.getOrganizador());
        m.put("requisitos", f.getRequisitos());
        m.put("inscripcion", f.getInscripcion());
        m.put("cupos", f.getCupos());
        m.put("destacado", f.isDestacado());
        m.put("fotos", f.getFotos() == null ? new String[0]
                : Arrays.stream(f.getFotos().split("\\R")).map(String::trim).filter(s -> !s.isEmpty()).toArray());
        return m;
    }
}
