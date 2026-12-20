package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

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

    @Test
    void filtraPorSeccionEventoYEmpresa() {
        Usuario empresa = em.persist(Datos.usuario("hyperbyte", Rol.EMPRESA));
        Evento copa = em.persist(Datos.evento(empresa));
        Banner enInicio = new Banner("HyperByte", "s", "#7c3aed");
        enInicio.setEmpresa(empresa);
        enInicio.setSecciones(Set.of(Seccion.INICIO, Seccion.EVENTO));
        enInicio.setEventos(Set.of(copa));
        em.persist(enInicio);
        Banner enBusqueda = new Banner("NovaSeat", "s", "#0ea5e9");
        enBusqueda.setSecciones(Set.of(Seccion.BUSQUEDA));
        em.persist(enBusqueda);
        Banner apagada = new Banner("Apagada", "s", "#000000");
        apagada.setSecciones(Set.of(Seccion.INICIO));
        apagada.setEventos(Set.of(copa));
        apagada.setActivo(false);
        em.persist(apagada);
        em.flush();

        assertThat(repo.activosEnSeccion(Seccion.INICIO)).extracting("marca").containsExactly("HyperByte");
        assertThat(repo.activosEnSeccion(Seccion.BUSQUEDA)).extracting("marca").containsExactly("NovaSeat");
        assertThat(repo.activosEnSeccion(Seccion.COMUNIDAD)).isEmpty();
        assertThat(repo.activosEnEvento(copa.getId())).extracting("marca").containsExactly("HyperByte");
        assertThat(repo.findByEmpresaUsernameOrderByIdAsc("hyperbyte")).extracting("marca").containsExactly("HyperByte");
        assertThat(repo.countByEmpresaUsername("hyperbyte")).isEqualTo(1);
        assertThat(repo.findAllByOrderByIdAsc()).hasSize(3);
    }
}
