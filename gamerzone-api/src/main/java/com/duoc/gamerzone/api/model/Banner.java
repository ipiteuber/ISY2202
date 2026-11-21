package com.duoc.gamerzone.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Entidad Banner - tabla BANNERS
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

    protected Banner() {
    }

    public Banner(String marca, String slogan, String color) {
        this.marca = marca;
        this.slogan = slogan;
        this.color = color;
    }

    public Long getId() { return id; }
    public String getMarca() { return marca; }
    public String getSlogan() { return slogan; }
    public String getColor() { return color; }
    public boolean isActivo() { return activo; }
}
