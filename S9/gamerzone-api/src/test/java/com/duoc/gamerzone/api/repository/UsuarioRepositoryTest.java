package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@PruebaRepositorio
class UsuarioRepositoryTest {

    @Autowired
    private TestEntityManager em;

    private Usuario gamer1;
    private Usuario gamer2;
    private Evento evento;

    @BeforeEach
    void datos() {
        gamer1 = em.persist(Datos.usuario("gamer1", Rol.USER));
        gamer2 = em.persist(Datos.usuario("gamer2", Rol.USER));
        evento = em.persist(Datos.evento(gamer1));
    }

    @Autowired
    private UsuarioRepository repo;

    @Test
    void buscaPorUsuarioYCorreoSinImportarMayusculas() {
        assertThat(repo.findByUsername("gamer1")).isPresent();
        assertThat(repo.existsByUsername("gamer2")).isTrue();
        assertThat(repo.existsByEmailIgnoreCase("GAMER1@TEST.CL")).isTrue();
        assertThat(repo.existsByEmailIgnoreCase("otro@test.cl")).isFalse();
    }

    @Test
    void cuentaAdministradoresActivos() {
        Usuario admin = Datos.usuario("admin", Rol.ADMIN);
        em.persist(admin);
        Usuario inactivo = Datos.usuario("admin2", Rol.ADMIN);
        inactivo.setActivo(false);
        em.persist(inactivo);
        assertThat(repo.countByRolAndActivoTrue(Rol.ADMIN)).isEqualTo(1);
        assertThat(repo.findAllByOrderByIdAsc()).extracting("username").containsExactly("gamer1", "gamer2", "admin", "admin2");
    }
}
