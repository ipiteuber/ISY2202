package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.EstadoComentario;

import static org.assertj.core.api.Assertions.assertThat;

@PruebaRepositorio
class ComentarioRepositoryTest {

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
    private ComentarioRepository repo;

    private Comentario comentario(Usuario autor, EstadoComentario estado) {
        Comentario c = new Comentario();
        c.setEvento(evento);
        c.setUsuario(autor);
        c.setTexto("texto " + estado);
        c.setEstado(estado);
        return em.persist(c);
    }

    @Test
    void cadaUsuarioVeLosPublicadosYSusPropiosEnRevision() {
        Comentario publicado = comentario(gamer1, EstadoComentario.PUBLICADO);
        Comentario pendienteDe2 = comentario(gamer2, EstadoComentario.PENDIENTE);
        Comentario rechazadoDe2 = comentario(gamer2, EstadoComentario.RECHAZADO);
        assertThat(repo.visibles(evento.getId(), "gamer1")).containsExactly(publicado);
        assertThat(repo.visibles(evento.getId(), "gamer2")).containsExactlyInAnyOrder(publicado, pendienteDe2, rechazadoDe2);
    }

    @Test
    void colaDeModeracionYBorradoPorEvento() {
        comentario(gamer1, EstadoComentario.PUBLICADO);
        Comentario pendiente = comentario(gamer2, EstadoComentario.PENDIENTE);
        assertThat(repo.porEstado(EstadoComentario.PENDIENTE)).containsExactly(pendiente);
        repo.borrarDeEvento(evento.getId());
        assertThat(repo.count()).isZero();
    }
}
