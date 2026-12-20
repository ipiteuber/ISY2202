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
class EventoRepositoryTest {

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
    private EventoRepository repo;

    @Test
    void opcionesDeFiltrosSinRepetir() {
        Evento otro = Datos.evento(gamer2);
        otro.setCiudad("Valparaíso");
        em.persist(otro);
        assertThat(repo.categorias()).containsExactly("Torneo");
        assertThat(repo.videojuegos()).containsExactly("Valorant");
        assertThat(repo.paises()).containsExactly("Chile");
        assertThat(repo.ciudades()).containsExactly("Santiago", "Valparaíso");
    }

    @Test
    void sumarVisitaActualizaLaBd() {
        repo.sumarVisita(evento.getId());
        em.clear();
        assertThat(repo.findById(evento.getId()).orElseThrow().getVisitas()).isEqualTo(1);
    }
}
