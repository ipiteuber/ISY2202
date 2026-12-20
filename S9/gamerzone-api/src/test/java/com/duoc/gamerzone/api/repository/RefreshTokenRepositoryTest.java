package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.RefreshToken;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@PruebaRepositorio
class RefreshTokenRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private RefreshTokenRepository repo;

    private final Instant manana = Instant.now().plusSeconds(86_400);

    private RefreshToken token(Usuario u, String hash, String familia, Instant expira) {
        return em.persist(new RefreshToken(u, hash, familia, expira));
    }

    @Test
    void revocaPorFamiliaYPorUsuario() {
        Usuario gamer1 = em.persist(Datos.usuario("gamer1", Rol.USER));
        Usuario gamer2 = em.persist(Datos.usuario("gamer2", Rol.USER));
        token(gamer1, "a".repeat(64), "f1", manana);
        token(gamer1, "b".repeat(64), "f2", manana);
        token(gamer2, "c".repeat(64), "f3", manana);

        assertThat(repo.findByTokenHash("a".repeat(64))).isPresent();
        assertThat(repo.revocarFamilia("f1")).isEqualTo(1);
        assertThat(repo.revocarDelUsuario(gamer1.getId())).isEqualTo(2);
        em.clear();
        assertThat(repo.findByTokenHash("c".repeat(64)).orElseThrow().isRevocado()).isFalse();
        assertThat(repo.findByTokenHash("b".repeat(64)).orElseThrow().isRevocado()).isTrue();
    }

    @Test
    void borraLosVencidos() {
        Usuario gamer1 = em.persist(Datos.usuario("gamer1", Rol.USER));
        token(gamer1, "d".repeat(64), "f1", Instant.now().minusSeconds(200_000));
        token(gamer1, "e".repeat(64), "f1", manana);
        assertThat(repo.borrarVencidos(Instant.now())).isEqualTo(1);
        assertThat(repo.count()).isEqualTo(1);
    }
}
