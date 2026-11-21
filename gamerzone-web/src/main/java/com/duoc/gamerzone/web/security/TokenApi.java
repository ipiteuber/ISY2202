package com.duoc.gamerzone.web.security;

import java.io.Serializable;
import java.time.Instant;

// JWT de la API que se guarda en la sesion del usuario
public record TokenApi(String jwt, Instant expiraEn) implements Serializable {
}
