package com.duoc.gamerzone.web.model;

import com.duoc.gamerzone.web.api.dto.PerfilDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

// Formulario del perfil gamer
public class Perfil {

    private String nombre;
    private String email;

    @NotBlank(message = "Elige un nombre de jugador")
    @Size(max = 25, message = "Máximo 25 caracteres")
    private String nombreJugador;

    private String avatar = "avatar-1.svg";
    private List<String> juegos = new ArrayList<>();

    private boolean notificarEmail = true;
    private boolean notificarNuevosEventos = true;
    private boolean notificarRecordatorios;

    public static Perfil de(PerfilDto dto) {
        Perfil p = new Perfil();
        p.setNombre(dto.nombre());
        p.setEmail(dto.email());
        p.setNombreJugador(dto.nombreJugador());
        p.setAvatar(dto.avatar());
        p.setJuegos(new ArrayList<>(dto.juegos()));
        p.setNotificarEmail(dto.notificarEmail());
        p.setNotificarNuevosEventos(dto.notificarNuevosEventos());
        p.setNotificarRecordatorios(dto.notificarRecordatorios());
        return p;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNombreJugador() { return nombreJugador; }
    public void setNombreJugador(String nombreJugador) { this.nombreJugador = nombreJugador; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public List<String> getJuegos() { return List.copyOf(juegos); }
    public void setJuegos(List<String> juegos) { this.juegos = juegos == null ? new ArrayList<>() : new ArrayList<>(juegos); }

    public boolean isNotificarEmail() { return notificarEmail; }
    public void setNotificarEmail(boolean notificarEmail) { this.notificarEmail = notificarEmail; }

    public boolean isNotificarNuevosEventos() { return notificarNuevosEventos; }
    public void setNotificarNuevosEventos(boolean notificarNuevosEventos) { this.notificarNuevosEventos = notificarNuevosEventos; }

    public boolean isNotificarRecordatorios() { return notificarRecordatorios; }
    public void setNotificarRecordatorios(boolean notificarRecordatorios) { this.notificarRecordatorios = notificarRecordatorios; }
}
