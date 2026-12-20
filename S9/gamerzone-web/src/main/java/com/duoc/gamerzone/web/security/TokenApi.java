package com.duoc.gamerzone.web.security;

import com.duoc.gamerzone.web.api.dto.LoginResponse;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Function;

// Tokens de la API que se guardan en la sesion del usuario.
// Las peticiones de una misma sesion pueden llegar en paralelo (pagina + imagenes),
// por eso la renovacion es synchronized: si dos usaran el mismo refresh token la API
// lo tomaria como robo y cerraria todas las sesiones.
public final class TokenApi implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Duration MARGEN = Duration.ofSeconds(30);

    // Candado privado: nadie de afuera puede bloquear la sesion sincronizando sobre este objeto
    private final Object[] candado = new Object[0];

    private String jwt;
    private Instant expiraEn;
    private String refresh;

    public TokenApi(String jwt, Instant expiraEn, String refresh) {
        this.jwt = jwt;
        this.expiraEn = expiraEn;
        this.refresh = refresh;
    }

    public static TokenApi de(LoginResponse login) {
        return new TokenApi(login.token(), login.expiraEn(), login.refreshToken());
    }

    // Devuelve un JWT vigente; si esta por vencer lo renueva con el refresh token
    public String vigente(Instant ahora, Function<String, LoginResponse> renovar) {
        synchronized (candado) {
            if (expiraEn.isBefore(ahora.plus(MARGEN))) {
                LoginResponse nuevo = renovar.apply(refresh);
                jwt = nuevo.token();
                expiraEn = nuevo.expiraEn();
                refresh = nuevo.refreshToken();
            }
            return jwt;
        }
    }

    public String refresh() {
        synchronized (candado) {
            return refresh;
        }
    }

    public Instant expiraEn() {
        synchronized (candado) {
            return expiraEn;
        }
    }
}
