package com.duoc.gamerzone.web.model;

import com.duoc.gamerzone.web.api.dto.MarcaDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Formulario de "Mis marcas" para las cuentas de empresa
public class MarcaForm {

    // Secciones del sitio donde puede aparecer la publicidad, con su nombre visible
    public static final Map<String, String> OPCIONES_SECCION = crearOpcionesSeccion();

    @NotBlank(message = "Ingresa el nombre de la marca")
    @Size(max = 40, message = "Máximo 40 caracteres")
    private String marca;

    @NotBlank(message = "Ingresa un slogan")
    @Size(max = 120, message = "Máximo 120 caracteres")
    private String slogan;

    @NotBlank(message = "Elige un color")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "El color no es válido")
    private String color = "#7c3aed";

    @NotEmpty(message = "Elige al menos una sección donde mostrar la publicidad")
    private List<String> secciones = new ArrayList<>(List.of("INICIO"));

    @Size(max = 20, message = "Puedes elegir hasta 20 eventos")
    private List<Long> eventos = new ArrayList<>();

    private static Map<String, String> crearOpcionesSeccion() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("INICIO", "Inicio");
        m.put("BUSQUEDA", "Búsqueda de eventos");
        m.put("EVENTO", "Detalle de evento");
        m.put("COMUNIDAD", "Comunidad (comentarios)");
        return Collections.unmodifiableMap(m);
    }

    public static MarcaForm de(MarcaDto dto) {
        MarcaForm f = new MarcaForm();
        f.setMarca(dto.marca());
        f.setSlogan(dto.slogan());
        f.setColor(dto.color());
        f.setSecciones(dto.secciones());
        f.setEventos(dto.idsEventos());
        return f;
    }

    public Map<String, Object> aMapa() {
        return Map.of("marca", marca, "slogan", slogan, "color", color,
                "secciones", List.copyOf(secciones), "eventos", List.copyOf(eventos));
    }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getSlogan() { return slogan; }
    public void setSlogan(String slogan) { this.slogan = slogan; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public List<String> getSecciones() { return List.copyOf(secciones); }
    public void setSecciones(List<String> secciones) { this.secciones = secciones == null ? new ArrayList<>() : new ArrayList<>(secciones); }

    public List<Long> getEventos() { return List.copyOf(eventos); }
    public void setEventos(List<Long> eventos) { this.eventos = eventos == null ? new ArrayList<>() : new ArrayList<>(eventos); }
}
