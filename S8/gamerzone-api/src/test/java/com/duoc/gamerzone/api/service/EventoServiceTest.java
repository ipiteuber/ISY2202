package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.dto.EventoRequest;
import com.duoc.gamerzone.api.dto.Interacciones;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Modalidad;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventoServiceTest {

    private final EventoRepository eventos = mock(EventoRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final InteraccionService interacciones = mock(InteraccionService.class);
    private final EventoService servicio = new EventoService(eventos, usuarios, interacciones);
    private final Usuario gamer1 = Datos.usuario("gamer1", Rol.USER);

    private EventoRequest request(boolean destacado) {
        return new EventoRequest(" Copa ", " d ", " Valorant ", " Torneo ", Modalidad.ONLINE, " Chile ", " Santiago ", " ",
                "https://example.com", LocalDateTime.of(2030, 1, 1, 10, 0), " Liga ", " r ", " i ", 10, true, null, null,
                null, null, null, destacado);
    }

    @Test
    void elLimiteDeResultadosQuedaEntreUnoYDoce() {
        when(eventos.findAll(any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(Datos.evento(gamer1))));
        assertThat(servicio.recientes(50)).hasSize(1);
        verify(eventos).findAll(PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "publicadoEn")));
        servicio.populares(0);
        verify(eventos).findAll(PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "visitas")));
    }

    @Test
    @SuppressWarnings("unchecked")
    void laBusquedaSoloUsaLosFiltrosQueVienenYEscapaComodines() {
        when(eventos.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(Datos.evento(gamer1)));
        assertThat(servicio.buscar("Copa%", "Valorant", "Torneo", "Chile", "Santiago", LocalDate.of(2030, 1, 1),
                Modalidad.ONLINE)).hasSize(1);
        ArgumentCaptor<Specification<Evento>> captor = ArgumentCaptor.forClass(Specification.class);
        verify(eventos).findAll(captor.capture(), eq(Sort.by("fechaHora")));

        Root<Evento> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);
        captor.getValue().toPredicate(root, mock(CriteriaQuery.class), cb);
        verify(cb).like(any(), eq("%copa\\%%"), eq('\\'));
        verify(cb).equal(any(), eq(Modalidad.ONLINE));

        CriteriaBuilder vacio = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);
        servicio.buscar(" ", null, "", null, null, null, null);
        ArgumentCaptor<Specification<Evento>> otro = ArgumentCaptor.forClass(Specification.class);
        verify(eventos, org.mockito.Mockito.times(2)).findAll(otro.capture(), any(Sort.class));
        otro.getAllValues().get(1).toPredicate(root, mock(CriteriaQuery.class), vacio);
        verify(vacio, never()).like(any(), any(String.class), any(Character.class));
    }

    @Test
    void detalleSumaUnaVisitaYTraeLaComunidad() {
        when(eventos.findById(1L)).thenReturn(Optional.of(Datos.evento(gamer1)));
        when(interacciones.de(1L, "gamer2")).thenReturn(Interacciones.vacias());
        assertThat(servicio.detalle(1L, "gamer2").autor()).isEqualTo("gamer1");
        verify(eventos).sumarVisita(1L);
        when(eventos.findById(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.detalle(2L, "gamer2")).hasMessageContaining("404");
    }

    @Test
    void filtrosVienenDeLaBd() {
        when(eventos.categorias()).thenReturn(List.of("Torneo"));
        var f = servicio.filtros();
        assertThat(f.categorias()).containsExactly("Torneo");
        assertThat(f.modalidades()).containsExactlyInAnyOrder("ONLINE", "PRESENCIAL");
    }

    @Test
    void crearGuardaAutorYSoloElAdminDestaca() {
        when(usuarios.findByUsername("gamer1")).thenReturn(Optional.of(gamer1));
        when(eventos.save(any())).thenAnswer(i -> i.getArgument(0));
        var creado = servicio.crear(request(true), "gamer1", false);
        assertThat(creado.autor()).isEqualTo("gamer1");
        assertThat(creado.nombre()).isEqualTo("Copa");
        assertThat(creado.direccion()).isNull();
        assertThat(creado.expositores()).isEmpty();

        ArgumentCaptor<Evento> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventos).save(captor.capture());
        assertThat(captor.getValue().isDestacado()).isFalse();

        Usuario admin = Datos.usuario("admin", Rol.ADMIN);
        when(usuarios.findByUsername("admin")).thenReturn(Optional.of(admin));
        servicio.crear(request(true), "admin", true);
        verify(eventos, org.mockito.Mockito.times(2)).save(captor.capture());
        assertThat(captor.getValue().isDestacado()).isTrue();
    }

    @Test
    void crearSinUsuarioValido() {
        when(usuarios.findByUsername("fantasma")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.crear(request(false), "fantasma", false)).hasMessageContaining("401");
    }

    @Test
    void soloElAutorOAdminEliminanYSeBorraLoQueCuelga() {
        Evento e = Datos.evento(gamer1);
        when(eventos.findById(1L)).thenReturn(Optional.of(e));
        assertThatThrownBy(() -> servicio.eliminar(1L, "gamer2", false)).hasMessageContaining("403");
        verify(eventos, never()).delete(any(Evento.class));
        servicio.eliminar(1L, "gamer2", true);
        verify(interacciones).borrarDeEvento(1L);
        verify(eventos).delete(e);
        when(eventos.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.eliminar(9L, "admin", true)).isInstanceOf(ResponseStatusException.class);
    }
}
