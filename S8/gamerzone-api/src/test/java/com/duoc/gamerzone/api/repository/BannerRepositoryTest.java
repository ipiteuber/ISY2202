package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Banner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@PruebaRepositorio
class BannerRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private BannerRepository repo;

    @Test
    void soloDevuelveLosActivos() {
        em.persist(new Banner("Activa", "s", "#000000"));
        Banner inactiva = new Banner("Inactiva", "s", "#ffffff");
        ReflectionTestUtils.setField(inactiva, "activo", false);
        em.persist(inactiva);
        assertThat(repo.findByActivoTrue()).extracting("marca").containsExactly("Activa");
    }
}
