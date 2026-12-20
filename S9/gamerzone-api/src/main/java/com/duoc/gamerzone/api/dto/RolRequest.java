package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Rol;
import jakarta.validation.constraints.NotNull;

// Nuevo rol para un usuario
public record RolRequest(@NotNull(message = "Indica el rol") Rol rol) {
}
