package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datos para registrar un usuario nuevo
public record RegistroRequest(
        @NotBlank(message = "Ingresa tu nombre")
        @Size(max = 60, message = "El nombre no puede superar 60 caracteres")
        String nombre,

        @NotBlank(message = "Ingresa un nombre de usuario")
        @Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "Usa entre 4 y 20 letras, números o _")
        String username,

        @NotBlank(message = "Ingresa tu correo")
        @Email(message = "El correo no es válido")
        @Size(max = 120)
        String email,

        @NotBlank(message = "Ingresa una contraseña")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
                message = "La contraseña debe tener al menos 8 caracteres, una letra y un número")
        String password) {
}
