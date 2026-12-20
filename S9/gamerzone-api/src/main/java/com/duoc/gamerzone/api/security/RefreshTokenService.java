package com.duoc.gamerzone.api.security;

import com.duoc.gamerzone.api.model.RefreshToken;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

// Refresh tokens con rotacion: cada uso entrega uno nuevo y el anterior queda revocado.
// Si llega un token ya usado, alguien lo copio, y se cierran todas las sesiones del usuario
@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);
    static final String SESION_EXPIRADA = "Tu sesión expiró. Inicia sesión nuevamente";
    static final String REUSO = "Se detectó un uso indebido de tu sesión. Inicia sesión nuevamente";

    private final RefreshTokenRepository repo;
    private final long diasValidez;
    private final SecureRandom random = new SecureRandom();

    public record Emitido(Usuario usuario, String valor, Instant expira) {
    }

    public RefreshTokenService(RefreshTokenRepository repo, @Value("${jwt.refresh-dias:7}") long diasValidez) {
        this.repo = repo;
        this.diasValidez = diasValidez;
    }

    // Nuevo login: empieza una familia nueva
    @Transactional
    public Emitido emitir(Usuario usuario) {
        repo.borrarVencidos(Instant.now().minus(1, ChronoUnit.DAYS));
        return guardar(usuario, UUID.randomUUID().toString());
    }

    // noRollbackFor: la revocacion por reuso debe quedar guardada aunque la respuesta sea 401
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public Emitido renovar(String valor) {
        RefreshToken actual = repo.findByTokenHash(hash(valor))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, SESION_EXPIRADA));
        Usuario usuario = actual.getUsuario();

        if (actual.isRevocado()) {
            repo.revocarDelUsuario(usuario.getId());
            log.warn("Refresh token reutilizado para el usuario {}. Se revocan todas sus sesiones", usuario.getId());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, REUSO);
        }
        if (actual.vencido(Instant.now()) || !usuario.isActivo()) {
            repo.revocarFamilia(actual.getFamilia());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, SESION_EXPIRADA);
        }

        actual.revocar();
        return guardar(usuario, actual.getFamilia());
    }

    // Cerrar sesion: revoca la familia del token. Si no existe no hace nada
    @Transactional
    public void cerrar(String valor) {
        repo.findByTokenHash(hash(valor)).ifPresent(t -> repo.revocarFamilia(t.getFamilia()));
    }

    @Transactional
    public void revocarTodos(Long usuarioId) {
        repo.revocarDelUsuario(usuarioId);
    }

    private Emitido guardar(Usuario usuario, String familia) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String valor = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expira = Instant.now().plus(diasValidez, ChronoUnit.DAYS);
        repo.save(new RefreshToken(usuario, hash(valor), familia, expira));
        return new Emitido(usuario, valor, expira);
    }

    static String hash(String valor) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
