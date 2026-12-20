package com.duoc.gamerzone.api.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Entidad Usuario - tabla USUARIOS. Incluye los datos del perfil gamer
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String username;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 60)
    private String nombre;

    // Hash BCrypt de la contrasena
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Rol rol = Rol.USER;

    // Solo para cuentas EMPRESA
    @Column(length = 80)
    private String empresa;

    @Column(name = "nombre_jugador", length = 25)
    private String nombreJugador;

    @Column(length = 30)
    private String avatar = "avatar-1.svg";

    @ElementCollection
    @CollectionTable(name = "usuario_juegos", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "juego", length = 40)
    private List<String> juegos = new ArrayList<>();

    private boolean notificarEmail = true;
    private boolean notificarNuevosEventos = true;
    private boolean notificarRecordatorios;

    // Una cuenta desactivada no puede iniciar sesion ni usar su token
    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public Long getId() { return id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getEmpresa() { return empresa; }

    // Nombre que se muestra en la publicidad: el de la empresa o, si no tiene, el de la persona
    public String nombreComercial() { return empresa == null || empresa.isBlank() ? nombre : empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }

    public String getNombreJugador() { return nombreJugador; }
    public void setNombreJugador(String nombreJugador) { this.nombreJugador = nombreJugador; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public List<String> getJuegos() { return List.copyOf(juegos); }
    public void setJuegos(List<String> juegos) { this.juegos = new ArrayList<>(juegos); }

    public boolean isNotificarEmail() { return notificarEmail; }
    public void setNotificarEmail(boolean notificarEmail) { this.notificarEmail = notificarEmail; }

    public boolean isNotificarNuevosEventos() { return notificarNuevosEventos; }
    public void setNotificarNuevosEventos(boolean notificarNuevosEventos) { this.notificarNuevosEventos = notificarNuevosEventos; }

    public boolean isNotificarRecordatorios() { return notificarRecordatorios; }
    public void setNotificarRecordatorios(boolean notificarRecordatorios) { this.notificarRecordatorios = notificarRecordatorios; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
}
