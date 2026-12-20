package com.duoc.gamerzone.web.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Formulario de registro
public class RegistroForm {

    @NotBlank(message = "Ingresa tu nombre")
    @Size(max = 60, message = "El nombre no puede superar 60 caracteres")
    private String nombre;

    @NotBlank(message = "Ingresa un nombre de usuario")
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "Usa entre 4 y 20 letras, números o _")
    private String username;

    @NotBlank(message = "Ingresa tu correo")
    @Email(message = "El correo no es válido")
    private String email;

    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
            message = "La contraseña debe tener al menos 8 caracteres, una letra y un número")
    private String password;

    private String confirmarPassword;

    // GAMER para jugadores, EMPRESA para marcas que publicitan en el sitio
    @Pattern(regexp = "^(GAMER|EMPRESA)$", message = "Elige un tipo de cuenta")
    private String tipo = "GAMER";

    @Size(max = 80, message = "El nombre de la empresa no puede superar 80 caracteres")
    private String empresa;

    public boolean esEmpresa() {
        return "EMPRESA".equals(tipo);
    }

    @AssertTrue(message = "Ingresa el nombre de la empresa")
    public boolean isEmpresaValida() {
        return !esEmpresa() || (empresa != null && !empresa.isBlank());
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmarPassword() { return confirmarPassword; }
    public void setConfirmarPassword(String confirmarPassword) { this.confirmarPassword = confirmarPassword; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }
}
