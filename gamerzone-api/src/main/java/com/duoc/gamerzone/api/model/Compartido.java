package com.duoc.gamerzone.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

// Entidad Compartido - tabla COMPARTIDOS. Eventos que un usuario comparte con la comunidad
@Entity
@Table(name = "compartidos", uniqueConstraints = @UniqueConstraint(name = "uk_compartido", columnNames = {"evento_id", "usuario_id"}))
public class Compartido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(length = 140)
    private String mensaje;

    @Column(name = "compartido_en", nullable = false)
    private LocalDateTime compartidoEn = LocalDateTime.now();

    public Long getId() { return id; }

    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
        this.compartidoEn = LocalDateTime.now();
    }

    public LocalDateTime getCompartidoEn() { return compartidoEn; }
}
