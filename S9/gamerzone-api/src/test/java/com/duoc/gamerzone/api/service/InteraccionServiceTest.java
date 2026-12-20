package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.Compartido;
import com.duoc.gamerzone.api.model.EstadoComentario;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.model.Valoracion;
import com.duoc.gamerzone.api.repository.ComentarioRepository;
import com.duoc.gamerzone.api.repository.CompartidoRepository;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.MediaRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import com.duoc.gamerzone.api.repository.ValoracionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InteraccionServiceTest {

    private final EventoRepository eventos = mock(EventoRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final MediaRepository media = mock(MediaRepository.class);
    private final ComentarioRepository comentarios = mock(ComentarioRepository.class);
    private final ValoracionRepository valoraciones = mock(ValoracionRepository.class);
    private final CompartidoRepository compartidos = mock(CompartidoRepository.class);
    private final ModeracionService moderacion = mock(ModeracionService.class);
    private final InteraccionService servicio = new InteraccionService(eventos, usuarios, media, comentarios,
            valoraciones, compartidos, moderacion);

    private final Usuario gamer1 = Datos.usuario("gamer1", Rol.USER);
    private final Usuario admin = Datos.usuario("admin", Rol.ADMIN);
    private final Evento evento = Datos.evento(gamer1);

    @BeforeEach
    void datos() {
        when(eventos.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarios.findByUsername("gamer1")).thenReturn(Optional.of(gamer1));
        when(usuarios.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(comentarios.save(any())).thenAnswer(i -> i.getArgument(0));
        when(compartidos.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void resumenDeComunidadConPromedioRedondeado() {
        when(valoraciones.promedio(1L)).thenReturn(4.3333);
        when(valoraciones.countByEventoId(1L)).thenReturn(3L);
        Valoracion mia = new Valoracion();
        mia.setEstrellas(5);
        when(valoraciones.findByEventoIdAndUsuarioUsername(1L, "gamer1")).thenReturn(Optional.of(mia));
        var c = servicio.de(1L, "gamer1");
        assertThat(c.promedio()).isEqualTo(4.3);
        assertThat(c.totalValoraciones()).isEqualTo(3);
        assertThat(c.miValoracion()).isEqualTo(5);

        when(valoraciones.promedio(2L)).thenReturn(null);
        assertThat(servicio.de(2L, "gamer1").promedio()).isZero();
    }

    @Test
    void elComentarioPasaPorModeracionSinImportarQuienLoEscribe() {
        when(moderacion.revisar(any())).thenReturn(new ModeracionService.Revision(EstadoComentario.PENDIENTE,
                ModeracionService.MOTIVO_OFENSIVO));
        var deUsuario = servicio.comentar(1L, "gamer1", "  texto  ");
        var deAdmin = servicio.comentar(1L, "admin", "texto");
        assertThat(deUsuario.estado()).isEqualTo("PENDIENTE");
        assertThat(deAdmin.estado()).isEqualTo("PENDIENTE");
        assertThat(deUsuario.texto()).isEqualTo("texto");
        assertThat(deUsuario.motivo()).isEqualTo(ModeracionService.MOTIVO_OFENSIVO);
    }

    @Test
    void soloElAutorOAdminEliminanComentarios() {
        Comentario c = new Comentario();
        c.setUsuario(gamer1);
        when(comentarios.findById(5L)).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> servicio.eliminarComentario(5L, "gamer2", false)).hasMessageContaining("403");
        servicio.eliminarComentario(5L, "GAMER1", false);
        servicio.eliminarComentario(5L, "admin", true);
        verify(comentarios, org.mockito.Mockito.times(2)).delete(c);
        when(comentarios.findById(6L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.eliminarComentario(6L, "admin", true)).hasMessageContaining("404");
    }

    @Test
    void valorarCreaOActualizaUnaSolaValoracion() {
        when(valoraciones.findByEventoIdAndUsuarioUsername(1L, "gamer1")).thenReturn(Optional.empty());
        when(valoraciones.promedio(1L)).thenReturn(5.0);
        when(valoraciones.countByEventoId(1L)).thenReturn(1L);
        assertThat(servicio.valorar(1L, "gamer1", 5).total()).isEqualTo(1);

        Valoracion existente = new Valoracion();
        existente.setEstrellas(5);
        when(valoraciones.findByEventoIdAndUsuarioUsername(1L, "gamer1")).thenReturn(Optional.of(existente));
        assertThat(servicio.valorar(1L, "gamer1", 2).miValoracion()).isEqualTo(2);
        assertThat(existente.getEstrellas()).isEqualTo(2);
    }

    @Test
    void compartirGuardaMensajeOpcional() {
        when(compartidos.findByEventoIdAndUsuarioUsername(1L, "gamer1")).thenReturn(Optional.empty());
        assertThat(servicio.compartir(1L, "gamer1", "  Vamos ").mensaje()).isEqualTo("Vamos");
        Compartido previo = new Compartido();
        previo.setUsuario(gamer1);
        previo.setEvento(evento);
        when(compartidos.findByEventoIdAndUsuarioUsername(1L, "gamer1")).thenReturn(Optional.of(previo));
        assertThat(servicio.compartir(1L, "gamer1", " ").mensaje()).isNull();
        assertThat(servicio.compartir(1L, "gamer1", null).mensaje()).isNull();
    }

    @Test
    void listasDeCompartidosConLimite() {
        Compartido c = new Compartido();
        c.setUsuario(gamer1);
        c.setEvento(evento);
        when(compartidos.recientes(PageRequest.of(0, 20))).thenReturn(List.of(c));
        when(compartidos.deUsuario("gamer1")).thenReturn(List.of(c));
        assertThat(servicio.recientes(100)).hasSize(1);
        assertThat(servicio.deUsuario("gamer1")).hasSize(1);
        servicio.recientes(-3);
        verify(compartidos).recientes(PageRequest.of(0, 1));
    }

    @Test
    void borrarEventoLimpiaTodoLoQueCuelga() {
        servicio.borrarDeEvento(1L);
        verify(media).borrarDeEvento(1L);
        verify(comentarios).borrarDeEvento(1L);
        verify(valoraciones).borrarDeEvento(1L);
        verify(compartidos).borrarDeEvento(1L);
    }

    @Test
    void eventoOUsuarioInexistentes() {
        when(eventos.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.comentar(9L, "gamer1", "x")).hasMessageContaining("404");
        when(usuarios.findByUsername("fantasma")).thenReturn(Optional.empty());
        when(moderacion.revisar(any())).thenReturn(new ModeracionService.Revision(EstadoComentario.PUBLICADO, null));
        assertThatThrownBy(() -> servicio.comentar(1L, "fantasma", "x")).hasMessageContaining("401");
    }
}
