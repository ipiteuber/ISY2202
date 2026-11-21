package com.duoc.gamerzone.web.api.dto;

import java.time.LocalDateTime;

// Evento compartido por un usuario
public record CompartidoDto(Long eventoId, String evento, String usuario, String mensaje, LocalDateTime fecha) {
}
