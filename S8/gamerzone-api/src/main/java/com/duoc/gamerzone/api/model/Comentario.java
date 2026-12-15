package com.duoc.gamerzone.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// Entidad Comentario - tabla COMENTARIOS
@Entity
@Table(name = "comentarios")
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 500)
    private String texto;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoComentario estado = EstadoComentario.PUBLICADO;

    // Por que quedo en revision, se le muestra al autor
    @Column(length = 120)
    private String motivo;

    @Column(name = "moderado_por", length = 20)
    private String moderadoPor;

    @Column(name = "moderado_en")
    private LocalDateTime moderadoEn;

    public Long getId() { return id; }

    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public LocalDateTime getCreadoEn() { return creadoEn; }

    public EstadoComentario getEstado() { return estado; }
    public void setEstado(EstadoComentario estado) { this.estado = estado; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getModeradoPor() { return moderadoPor; }
    public LocalDateTime getModeradoEn() { return moderadoEn; }

    // Deja registro de que administrador tomo la decision y cuando
    public void moderar(EstadoComentario nuevoEstado, String administrador) {
        this.estado = nuevoEstado;
        this.moderadoPor = administrador;
        this.moderadoEn = LocalDateTime.now();
    }
}
