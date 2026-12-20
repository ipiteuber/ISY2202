package com.duoc.gamerzone.api.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Entidad Evento - tabla EVENTOS
@Entity
@Table(name = "eventos")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(nullable = false, length = 60)
    private String videojuego;

    @Column(nullable = false, length = 30)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Modalidad modalidad;

    @Column(nullable = false, length = 50)
    private String pais;

    @Column(nullable = false, length = 60)
    private String ciudad;

    // Presencial usa direccion y online usa enlace de acceso
    @Column(length = 150)
    private String direccion;

    @Column(name = "enlace_acceso", length = 255)
    private String enlaceAcceso;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, length = 100)
    private String organizador;

    @Column(nullable = false, length = 1000)
    private String requisitos;

    @Column(nullable = false, length = 1000)
    private String inscripcion;

    private Integer cupos;

    private boolean estacionamiento;
    private boolean comida;
    private boolean alojamiento;

    @Column(length = 120)
    private String locomocion;

    @ElementCollection
    @CollectionTable(name = "evento_expositores", joinColumns = @JoinColumn(name = "evento_id"))
    @OrderColumn(name = "orden")
    @Column(name = "expositor", length = 100)
    private List<String> expositores = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "evento_fotos", joinColumns = @JoinColumn(name = "evento_id"))
    @OrderColumn(name = "orden")
    @Column(name = "foto", length = 255)
    private List<String> fotos = new ArrayList<>();

    private boolean destacado;

    // Se usa para ordenar los eventos populares
    private int visitas;

    @Column(name = "publicado_en", nullable = false)
    private LocalDateTime publicadoEn = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    public Long getId() { return id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getVideojuego() { return videojuego; }
    public void setVideojuego(String videojuego) { this.videojuego = videojuego; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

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

    public boolean isEstacionamiento() { return estacionamiento; }
    public void setEstacionamiento(boolean estacionamiento) { this.estacionamiento = estacionamiento; }

    public boolean isComida() { return comida; }
    public void setComida(boolean comida) { this.comida = comida; }

    public boolean isAlojamiento() { return alojamiento; }
    public void setAlojamiento(boolean alojamiento) { this.alojamiento = alojamiento; }

    public String getLocomocion() { return locomocion; }
    public void setLocomocion(String locomocion) { this.locomocion = locomocion; }

    public List<String> getExpositores() { return List.copyOf(expositores); }
    public void setExpositores(List<String> expositores) { this.expositores = new ArrayList<>(expositores); }

    public List<String> getFotos() { return List.copyOf(fotos); }
    public void setFotos(List<String> fotos) { this.fotos = new ArrayList<>(fotos); }

    public boolean isDestacado() { return destacado; }
    public void setDestacado(boolean destacado) { this.destacado = destacado; }

    public int getVisitas() { return visitas; }
    public void setVisitas(int visitas) { this.visitas = visitas; }

    public LocalDateTime getPublicadoEn() { return publicadoEn; }
    public void setPublicadoEn(LocalDateTime publicadoEn) { this.publicadoEn = publicadoEn; }

    public Usuario getAutor() { return autor; }

    // El autor y el ADMIN pueden modificar el evento
    public boolean puedeEditar(String username, boolean esAdmin) {
        return esAdmin || autor.getUsername().equalsIgnoreCase(username);
    }
    public void setAutor(Usuario autor) { this.autor = autor; }
}
