package com.duoc.gamerzone.api.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Cuenta los logins fallidos por usuario y lo bloquea 2 minutos al quinto fallo
@Component
public class IntentosLogin {

    public static final int MAX_FALLOS = 5;
    public static final Duration BLOQUEO = Duration.ofMinutes(2);
    private static final Duration VENTANA = Duration.ofMinutes(15);

    private final Map<String, Intento> intentos = new ConcurrentHashMap<>();
    private final Clock reloj;

    @Autowired
    public IntentosLogin() {
        this(Clock.systemUTC());
    }

    // Las pruebas pasan un reloj propio para simular el paso del tiempo
    IntentosLogin(Clock reloj) {
        this.reloj = reloj;
    }

    public boolean estaBloqueado(String username) {
        Intento i = intentos.get(clave(username));
        return i != null && i.bloqueadoHasta() != null && reloj.instant().isBefore(i.bloqueadoHasta());
    }

    public void registrarFallo(String username) {
        Instant ahora = reloj.instant();
        if (intentos.size() > 1000) {
            intentos.values().removeIf(i -> i.ultimoFallo().plus(VENTANA).isBefore(ahora));
        }
        intentos.compute(clave(username), (k, i) -> {
            // Si el ultimo fallo es antiguo o ya paso el bloqueo, se parte de cero
            boolean reiniciar = i == null || i.ultimoFallo().plus(VENTANA).isBefore(ahora)
                    || (i.bloqueadoHasta() != null && !ahora.isBefore(i.bloqueadoHasta()));
            int fallos = reiniciar ? 1 : i.fallos() + 1;
            return new Intento(fallos, ahora, fallos >= MAX_FALLOS ? ahora.plus(BLOQUEO) : null);
        });
    }

    public void limpiar(String username) {
        intentos.remove(clave(username));
    }

    private static String clave(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private record Intento(int fallos, Instant ultimoFallo, Instant bloqueadoHasta) {
    }
}
