package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import com.duoc.gamerzone.api.model.Media;
import com.duoc.gamerzone.api.model.TipoMedia;

import static org.assertj.core.api.Assertions.assertThat;

@PruebaRepositorio
class MediaRepositoryTest {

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
    private MediaRepository repo;

    @Test
    void listarNoCargaLosBytes() {
        Media m = new Media();
        m.setEvento(evento);
        m.setTipo(TipoMedia.VIDEO);
        m.setContentType("video/mp4");
        m.setDatos(new byte[]{1, 2, 3});
        m.setTamano(3);
        m.setSubidoPor(gamer1);
        em.persist(m);
        var lista = repo.listar(evento.getId());
        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).tipo()).isEqualTo("VIDEO");
        assertThat(repo.countByEventoId(evento.getId())).isEqualTo(1);
        repo.borrarDeEvento(evento.getId());
        assertThat(repo.count()).isZero();
    }
}
