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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

// Entidad Banner - tabla BANNERS. Es la marca que publica una empresa
@Entity
@Table(name = "banners")
public class Banner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String marca;

    @Column(nullable = false, length = 120)
    private String slogan;

    @Column(nullable = false, length = 7)
    private String color;

    private boolean activo = true;

    // Usuario EMPRESA dueno de la marca
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id")
    private Usuario empresa;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "banner_secciones", joinColumns = @JoinColumn(name = "banner_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "seccion", length = 12)
    private Set<Seccion> secciones = EnumSet.noneOf(Seccion.class);

    // Eventos donde la marca estara presente
    @ManyToMany
    @JoinTable(name = "banner_eventos", joinColumns = @JoinColumn(name = "banner_id"),
            inverseJoinColumns = @JoinColumn(name = "evento_id"))
    private Set<Evento> eventos = new LinkedHashSet<>();

    protected Banner() {
    }

    public Banner(String marca, String slogan, String color) {
        this.marca = marca;
        this.slogan = slogan;
        this.color = color;
    }

    public Long getId() { return id; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getSlogan() { return slogan; }
    public void setSlogan(String slogan) { this.slogan = slogan; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Usuario getEmpresa() { return empresa; }
    public void setEmpresa(Usuario empresa) { this.empresa = empresa; }

    public Set<Seccion> getSecciones() { return Set.copyOf(secciones); }
    public void setSecciones(Set<Seccion> secciones) {
        this.secciones.clear();
        this.secciones.addAll(secciones);
    }

    public Set<Evento> getEventos() { return Set.copyOf(eventos); }
    public void setEventos(Set<Evento> eventos) {
        this.eventos.clear();
        this.eventos.addAll(eventos);
    }
}
