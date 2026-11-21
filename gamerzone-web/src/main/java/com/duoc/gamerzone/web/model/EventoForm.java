package com.duoc.gamerzone.web.model;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

// Formulario para publicar un evento
public class EventoForm {

    @NotBlank(message = "Obligatorio") @Size(max = 100)
    private String nombre;

    @NotBlank(message = "Obligatorio") @Size(max = 2000)
    private String descripcion;

    @NotBlank(message = "Obligatorio") @Size(max = 60)
    private String videojuego;

    @NotBlank(message = "Obligatorio") @Size(max = 30)
    private String categoria;

    @NotBlank(message = "Obligatorio")
    private String modalidad = "PRESENCIAL";

    @NotBlank(message = "Obligatorio") @Size(max = 50)
    private String pais = "Chile";

    @NotBlank(message = "Obligatorio") @Size(max = 60)
    private String ciudad;

    @Size(max = 150)
    private String direccion;

    @Size(max = 255)
    private String enlaceAcceso;

    @NotNull(message = "Obligatorio")
    @Future(message = "Debe ser una fecha futura")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaHora;

    @NotBlank(message = "Obligatorio") @Size(max = 100)
    private String organizador;

    @NotBlank(message = "Obligatorio") @Size(max = 1000)
    private String requisitos;

    @NotBlank(message = "Obligatorio") @Size(max = 1000)
    private String inscripcion;

    @PositiveOrZero(message = "Debe ser 0 o más")
    private Integer cupos;

    // Una URL o nombre de imagen por linea
    private String fotos;

    private boolean destacado;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getVideojuego() { return videojuego; }
    public void setVideojuego(String videojuego) { this.videojuego = videojuego; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getEnlaceAcceso() { return enlaceAcceso; }
    public void setEnlaceAcceso(String enlaceAcceso) { this.enlaceAcceso = enlaceAcceso; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getOrganizador() { return organizador; }
    public void setOrganizador(String organizador) { this.organizador = organizador; }

    public String getRequisitos() { return requisitos; }
    public void setRequisitos(String requisitos) { this.requisitos = requisitos; }

    public String getInscripcion() { return inscripcion; }
    public void setInscripcion(String inscripcion) { this.inscripcion = inscripcion; }

    public Integer getCupos() { return cupos; }
    public void setCupos(Integer cupos) { this.cupos = cupos; }

    public String getFotos() { return fotos; }
    public void setFotos(String fotos) { this.fotos = fotos; }

    public boolean isDestacado() { return destacado; }
    public void setDestacado(boolean destacado) { this.destacado = destacado; }
}
