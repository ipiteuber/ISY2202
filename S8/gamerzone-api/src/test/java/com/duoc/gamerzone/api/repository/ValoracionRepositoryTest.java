package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import com.duoc.gamerzone.api.model.Valoracion;

import static org.assertj.core.api.Assertions.assertThat;

@PruebaRepositorio
class ValoracionRepositoryTest {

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
    private ValoracionRepository repo;

    private void valorar(Usuario u, int estrellas) {
        Valoracion v = new Valoracion();
        v.setEvento(evento);
        v.setUsuario(u);
        v.setEstrellas(estrellas);
        em.persist(v);
    }

    @Test
    void promedioYValoracionPropia() {
        valorar(gamer1, 5);
        valorar(gamer2, 2);
        assertThat(repo.promedio(evento.getId())).isEqualTo(3.5);
        assertThat(repo.countByEventoId(evento.getId())).isEqualTo(2);
        assertThat(repo.findByEventoIdAndUsuarioUsername(evento.getId(), "gamer2").orElseThrow().getEstrellas()).isEqualTo(2);
        repo.borrarDeEvento(evento.getId());
        assertThat(repo.promedio(evento.getId())).isNull();
    }
}
