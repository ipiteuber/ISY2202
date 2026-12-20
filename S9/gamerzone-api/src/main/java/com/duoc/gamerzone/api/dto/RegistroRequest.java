package com.duoc.gamerzone.api.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datos para registrar un usuario nuevo (gamer o empresa)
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
        String password,

        // GAMER o EMPRESA. Si no viene se registra como gamer
        @Pattern(regexp = "^(GAMER|EMPRESA)$", message = "Tipo de cuenta no válido")
        String tipo,

        @Size(max = 80, message = "El nombre de la empresa no puede superar 80 caracteres")
        String empresa) {

    public RegistroRequest(String nombre, String username, String email, String password) {
        this(nombre, username, email, password, null, null);
    }

    public boolean esEmpresa() {
        return "EMPRESA".equals(tipo);
    }

    @AssertTrue(message = "Ingresa el nombre de la empresa")
    public boolean isEmpresaValida() {
        return !esEmpresa() || (empresa != null && !empresa.isBlank());
    }
}
