package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.dto.MarcaRequest;
import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.BannerRepository;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarcaServiceTest {

    private final BannerRepository bannerRepo = mock(BannerRepository.class);
    private final EventoRepository eventoRepo = mock(EventoRepository.class);
    private final UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    private final MarcaService servicio = new MarcaService(bannerRepo, eventoRepo, usuarioRepo);

    private final Usuario empresa = empresa("hyperbyte", "HyperByte SpA");
    private final Evento copa = Datos.conId(Datos.evento(empresa), 1L);

    private static Usuario empresa(String username, String nombre) {
        Usuario u = Datos.usuario(username, Rol.EMPRESA);
        u.setEmpresa(nombre);
        return u;
    }

    private MarcaRequest request(List<Long> eventos) {
        return new MarcaRequest(" HyperByte ", " Periféricos ", "#7c3aed", Set.of(Seccion.INICIO, Seccion.EVENTO), eventos);
    }

    private Banner marcaDe(Usuario duena, long id) {
        Banner b = Datos.conId(new Banner("HyperByte", "Periféricos", "#7c3aed"), id);
        b.setEmpresa(duena);
        when(bannerRepo.findById(id)).thenReturn(Optional.of(b));
        return b;
    }

    @Test
    void creaLaMarcaConSusSeccionesYEventos() {
        when(usuarioRepo.findByUsername("hyperbyte")).thenReturn(Optional.of(empresa));
        when(eventoRepo.findAllById(List.of(1L))).thenReturn(List.of(copa));
        when(bannerRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        var dto = servicio.crear(request(List.of(1L)), "hyperbyte");
        assertThat(dto.marca()).isEqualTo("HyperByte");
        assertThat(dto.slogan()).isEqualTo("Periféricos");
        assertThat(dto.empresa()).isEqualTo("HyperByte SpA");
        assertThat(dto.secciones()).containsExactly("INICIO", "EVENTO");
        assertThat(dto.eventos()).extracting("nombre").containsExactly("Copa de prueba");
    }

    @Test
    void noAceptaEventosQueNoExisten() {
        when(usuarioRepo.findByUsername("hyperbyte")).thenReturn(Optional.of(empresa));
        when(eventoRepo.findAllById(List.of(1L, 99L))).thenReturn(List.of(copa));
        assertThatThrownBy(() -> servicio.crear(request(List.of(1L, 99L)), "hyperbyte"))
                .hasMessageContaining("400").hasMessageContaining("no existe");
        verify(bannerRepo, never()).save(any());
    }

    @Test
    void hayUnLimiteDeMarcasPorEmpresa() {
        when(bannerRepo.countByEmpresaUsername("hyperbyte")).thenReturn((long) MarcaService.MAX_MARCAS);
        assertThatThrownBy(() -> servicio.crear(request(List.of()), "hyperbyte")).hasMessageContaining("409");
    }

    @Test
    void usuarioInexistenteNoCreaMarcas() {
        assertThatThrownBy(() -> servicio.crear(request(List.of()), "fantasma")).hasMessageContaining("401");
    }

    @Test
    void laEmpresaEditaYDesactivaSoloSusMarcas() {
        Banner propia = marcaDe(empresa, 5L);
        when(eventoRepo.findAllById(List.of())).thenReturn(List.of());
        var dto = servicio.actualizar(5L, request(List.of()), "hyperbyte");
        assertThat(dto.marca()).isEqualTo("HyperByte");
        assertThat(servicio.cambiarActivo(5L, false, "hyperbyte", false).activo()).isFalse();
        assertThat(propia.isActivo()).isFalse();

        // Otra empresa recibe 404 para no saber que la marca existe
        assertThatThrownBy(() -> servicio.actualizar(5L, request(List.of()), "otra_empresa")).hasMessageContaining("404");
        assertThatThrownBy(() -> servicio.cambiarActivo(5L, true, "otra_empresa", false)).hasMessageContaining("404");
    }

    @Test
    void lasMarcasSinEmpresaSoloLasCambiaUnAdmin() {
        Banner sinEmpresa = marcaDe(null, 6L);
        assertThatThrownBy(() -> servicio.cambiarActivo(6L, false, "hyperbyte", false)).hasMessageContaining("404");
        assertThat(servicio.cambiarActivo(6L, false, "admin", true).activo()).isFalse();
        assertThat(sinEmpresa.isActivo()).isFalse();
        assertThatThrownBy(() -> servicio.cambiarActivo(77L, false, "admin", true)).hasMessageContaining("404");
    }

    @Test
    void listaPorSeccionEventoEmpresaYTodas() {
        Banner b = marcaDe(empresa, 1L);
        when(bannerRepo.activosEnSeccion(Seccion.BUSQUEDA)).thenReturn(List.of(b));
        when(bannerRepo.activosEnEvento(1L)).thenReturn(List.of(b));
        when(bannerRepo.findByEmpresaUsernameOrderByIdAsc("hyperbyte")).thenReturn(List.of(b));
        when(bannerRepo.findAllByOrderByIdAsc()).thenReturn(List.of(b));
        assertThat(servicio.enSeccion(Seccion.BUSQUEDA)).extracting("marca").containsExactly("HyperByte");
        assertThat(servicio.enEvento(1L)).extracting("empresa").containsExactly("HyperByte SpA");
        assertThat(servicio.deEmpresa("hyperbyte")).extracting("id").containsExactly(1L);
        assertThat(servicio.todas()).hasSize(1);
    }
}
