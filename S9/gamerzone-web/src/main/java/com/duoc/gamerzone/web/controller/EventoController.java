package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.dto.EventoDetalle;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

import java.util.LinkedHashMap;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

// Controlador de busqueda y detalle de eventos
@Controller
public class EventoController {

    private static final List<String> FILTROS = List.of("nombre", "videojuego", "categoria", "pais", "ciudad", "desde", "modalidad");

    private final ApiClient apiClient;
    private final String urlPublica;

    public EventoController(ApiClient apiClient, @Value("${gamerzone.url-publica}") String urlPublica) {
        this.apiClient = apiClient;
        this.urlPublica = urlPublica;
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam Map<String, String> params, Model model) {
        // Solo se mandan a la API los filtros conocidos
        Map<String, String> filtros = new LinkedHashMap<>();
        FILTROS.forEach(f -> filtros.put(f, params.getOrDefault(f, "").trim()));

        model.addAttribute("eventos", apiClient.buscar(filtros));
        model.addAttribute("opciones", apiClient.filtros());
        model.addAttribute("f", filtros);
        model.addAttribute("banners", apiClient.banners("BUSQUEDA"));
        return "buscar";
    }

    @GetMapping("/evento/{id}")
    public String detalle(@PathVariable long id, Model model) {
        EventoDetalle evento = apiClient.detalle(id);
        model.addAttribute("evento", evento);
        model.addAttribute("compartir", enlacesCompartir(id, evento.nombre()));
        model.addAttribute("presentes", apiClient.bannersEvento(id));
        model.addAttribute("banners", apiClient.banners("EVENTO"));
        model.addAttribute("bannersComunidad", apiClient.banners("COMUNIDAD"));
        return "evento";
    }

    // La URL publica viene de la configuracion, no del Host de la peticion
    private Map<String, String> enlacesCompartir(long id, String nombre) {
        String url = urlPublica + "/evento/" + id;
        String u = UriUtils.encode(url, StandardCharsets.UTF_8);
        String texto = UriUtils.encode(nombre + " en GamerZone", StandardCharsets.UTF_8);
        Map<String, String> enlaces = new LinkedHashMap<>();
        enlaces.put("url", url);
        enlaces.put("whatsapp", "https://wa.me/?text=" + texto + "%20" + u);
        enlaces.put("x", "https://twitter.com/intent/tweet?text=" + texto + "&url=" + u);
        enlaces.put("facebook", "https://www.facebook.com/sharer/sharer.php?u=" + u);
        return enlaces;
    }

    // La API revisa que sea el autor o un ADMIN
    @PostMapping("/evento/{id}/eliminar")
    public String eliminar(@PathVariable long id, RedirectAttributes redirect) {
        apiClient.eliminarEvento(id);
        redirect.addFlashAttribute("mensaje", "Evento eliminado");
        return "redirect:/buscar";
    }
}
