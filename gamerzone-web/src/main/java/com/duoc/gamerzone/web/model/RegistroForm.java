package com.duoc.gamerzone.web.model;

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
}
