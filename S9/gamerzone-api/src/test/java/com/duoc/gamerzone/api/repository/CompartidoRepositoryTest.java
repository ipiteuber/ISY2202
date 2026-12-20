package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import com.duoc.gamerzone.api.model.Compartido;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@PruebaRepositorio
class CompartidoRepositoryTest {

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
    private CompartidoRepository repo;

    private Compartido compartir(Usuario u, String mensaje) {
        Compartido c = new Compartido();
        c.setEvento(evento);
        c.setUsuario(u);
        c.setMensaje(mensaje);
        return em.persist(c);
    }

    @Test
    void recientesPrimeroYPorUsuario() throws Exception {
        compartir(gamer1, "primero");
        Thread.sleep(5);
        compartir(gamer2, "segundo");
        assertThat(repo.recientes(PageRequest.of(0, 1))).extracting("mensaje").containsExactly("segundo");
        assertThat(repo.deUsuario("gamer1")).extracting("mensaje").containsExactly("primero");
        assertThat(repo.findByEventoIdAndUsuarioUsername(evento.getId(), "gamer2")).isPresent();
        assertThat(repo.countByEventoId(evento.getId())).isEqualTo(2);
        repo.borrarDeEvento(evento.getId());
        assertThat(repo.count()).isZero();
    }
}
