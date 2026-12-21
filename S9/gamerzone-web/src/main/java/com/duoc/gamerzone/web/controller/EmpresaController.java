package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.dto.MarcaDto;
import com.duoc.gamerzone.web.model.MarcaForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

// "Mis marcas": la empresa administra su publicidad, donde aparece y en que eventos estara
@Controller
@RequestMapping("/empresa/marcas")
public class EmpresaController {

    private static final String LISTA = "empresa-marcas";
    private static final String FORM = "empresa-marca-form";
    private static final String VOLVER = "redirect:/empresa/marcas";

    private final ApiClient apiClient;

    public EmpresaController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("marcas", apiClient.misMarcas());
        return LISTA;
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        return formulario(model, new MarcaForm(), null);
    }

    @GetMapping("/{id}")
    public String editar(@PathVariable long id, Model model) {
        // La API solo devuelve las marcas de la empresa con sesion iniciada
        MarcaDto marca = apiClient.misMarcas().stream()
                .filter(m -> m.id() == id)
                .findFirst()
                .orElseThrow(() -> new ApiException(404, "Marca no encontrada", Map.of()));
        return formulario(model, MarcaForm.de(marca), id);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("marca") MarcaForm form, BindingResult result, Model model,
                        RedirectAttributes redirect) {
        return guardar(form, result, model, redirect, null);
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable long id, @Valid @ModelAttribute("marca") MarcaForm form,
                             BindingResult result, Model model, RedirectAttributes redirect) {
        return guardar(form, result, model, redirect, id);
    }

    @PostMapping("/{id}/activo")
    public String activo(@PathVariable long id, @RequestParam boolean activo, RedirectAttributes redirect) {
        try {
            apiClient.activarMarca(id, activo);
            redirect.addFlashAttribute("mensaje", activo ? "Publicidad activada" : "Publicidad pausada");
        } catch (ApiException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return VOLVER;
    }

    private String guardar(MarcaForm form, BindingResult result, Model model, RedirectAttributes redirect, Long id) {
        if (result.hasErrors()) {
            return formulario(model, form, id);
        }
        try {
            if (id == null) {
                apiClient.crearMarca(form.aMapa());
            } else {
                apiClient.actualizarMarca(id, form.aMapa());
            }
        } catch (ApiException e) {
            if (e.getErrores().isEmpty()) {
                result.reject("api", e.getMessage());
            } else {
                e.getErrores().forEach((campo, msg) -> result.rejectValue(campo, "api", msg));
            }
            return formulario(model, form, id);
        }
        redirect.addFlashAttribute("mensaje", id == null ? "Marca creada" : "Marca actualizada");
        return VOLVER;
    }

    private String formulario(Model model, MarcaForm form, Long id) {
        model.addAttribute("marca", form);
        model.addAttribute("marcaId", id);
        model.addAttribute("secciones", MarcaForm.OPCIONES_SECCION);
        model.addAttribute("eventos", apiClient.buscar(Map.of()));
        return FORM;
    }
}
