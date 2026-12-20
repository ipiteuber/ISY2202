package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Modalidad;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EventoRequestTest {

    private EventoRequest con(String enlace, LocalDateTime fecha, List<String> fotos) {
        return new EventoRequest("Copa", "d", "Valorant", "Torneo", Modalidad.ONLINE, "Chile", "Santiago", null,
                enlace, fecha, "Liga", "r", "i", 10, true, false, false, null, List.of(), fotos, false);
    }

    @Test
    void aceptaUnEventoValido() {
        assertThat(Datos.validar(con("https://example.com", LocalDateTime.now().plusDays(3), List.of("copa-lol-1.svg"))))
                .isEmpty();
    }

    @Test
    void rechazaFotosExternasEnlacesSinHttpsYFechasPasadas() {
        assertThat(Datos.validar(con("", LocalDateTime.now().plusDays(1), List.of("https://otro.com/a.jpg")))).hasSize(1);
        assertThat(Datos.validar(con("http://inseguro.com", LocalDateTime.now().plusDays(1), List.of()))).hasSize(1);
        assertThat(Datos.validar(con("", LocalDateTime.now().minusDays(1), List.of()))).hasSize(1);
    }
}
