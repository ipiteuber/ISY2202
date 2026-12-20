package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Media;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.TipoMedia;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.MediaRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MediaServiceTest {

    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00};
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0};
    private static final byte[] MP4 = {0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2', 0, 0};
    private static final byte[] WEBM = {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3, 0};

    private final MediaRepository medias = mock(MediaRepository.class);
    private final EventoRepository eventos = mock(EventoRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final MediaService servicio = new MediaService(medias, eventos, usuarios);
    private final Usuario gamer1 = Datos.usuario("gamer1", Rol.USER);
    private final Evento evento = Datos.evento(gamer1);

    @BeforeEach
    void datos() {
        when(eventos.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarios.findByUsername("gamer1")).thenReturn(Optional.of(gamer1));
        when(medias.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    private MockMultipartFile archivo(byte[] datos) {
        return new MockMultipartFile("archivo", "x", "image/png", datos);
    }

    @Test
    void detectaElTipoPorLosBytesDelArchivo() {
        when(usuarios.findByUsername("admin")).thenReturn(Optional.of(Datos.usuario("admin", Rol.ADMIN)));
        assertThat(servicio.subir(1L, archivo(JPG), "gamer1", false).tipo()).isEqualTo("FOTO");
        assertThat(servicio.subir(1L, archivo(PNG), "gamer1", false).tipo()).isEqualTo("FOTO");
        assertThat(servicio.subir(1L, archivo(MP4), "gamer1", false).tipo()).isEqualTo("VIDEO");
        assertThat(servicio.subir(1L, archivo(WEBM), "admin", true).tipo()).isEqualTo("VIDEO");
    }

    @Test
    void rechazaArchivosDisfrazadosVaciosOMuyCortos() {
        assertThatThrownBy(() -> servicio.subir(1L, archivo("<html>".getBytes()), "gamer1", false)).hasMessageContaining("415");
        assertThatThrownBy(() -> servicio.subir(1L, archivo(new byte[]{(byte) 0x89}), "gamer1", false)).hasMessageContaining("415");
        assertThatThrownBy(() -> servicio.subir(1L, archivo(new byte[0]), "gamer1", false)).hasMessageContaining("400");
        assertThatThrownBy(() -> servicio.subir(1L, null, "gamer1", false)).hasMessageContaining("400");
    }

    @Test
    void respetaLosLimitesDeTamanoYCantidad() {
        byte[] fotoGrande = new byte[MediaService.MAX_FOTO + 1];
        System.arraycopy(PNG, 0, fotoGrande, 0, PNG.length);
        assertThatThrownBy(() -> servicio.subir(1L, archivo(fotoGrande), "gamer1", false)).hasMessageContaining("413");
        byte[] videoGrande = new byte[MediaService.MAX_VIDEO + 1];
        System.arraycopy(MP4, 0, videoGrande, 0, MP4.length);
        assertThatThrownBy(() -> servicio.subir(1L, archivo(videoGrande), "gamer1", false)).hasMessageContaining("413");
        when(medias.countByEventoId(1L)).thenReturn((long) MediaService.MAX_POR_EVENTO);
        assertThatThrownBy(() -> servicio.subir(1L, archivo(PNG), "gamer1", false)).hasMessageContaining("409");
    }

    @Test
    void soloElAutorOAdminSuben() {
        assertThatThrownBy(() -> servicio.subir(1L, archivo(PNG), "gamer2", false)).hasMessageContaining("403");
        when(eventos.findById(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.subir(2L, archivo(PNG), "gamer1", false)).hasMessageContaining("404");
        when(usuarios.findByUsername("admin")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.subir(1L, archivo(PNG), "admin", true)).hasMessageContaining("401");
    }

    @Test
    void archivoQueNoSePuedeLeer() throws IOException {
        MultipartFile roto = mock(MultipartFile.class);
        when(roto.isEmpty()).thenReturn(false);
        when(roto.getBytes()).thenThrow(new IOException("disco"));
        assertThatThrownBy(() -> servicio.subir(1L, roto, "gamer1", false)).hasMessageContaining("No se pudo leer");
    }

    @Test
    void obtenerYEliminarConPermisos() {
        Media m = new Media();
        m.setEvento(evento);
        m.setTipo(TipoMedia.FOTO);
        when(medias.findById(7L)).thenReturn(Optional.of(m));
        assertThat(servicio.obtener(7L)).isSameAs(m);
        assertThatThrownBy(() -> servicio.eliminar(7L, "gamer2", false)).hasMessageContaining("403");
        servicio.eliminar(7L, "gamer1", false);
        verify(medias).delete(m);
        when(medias.findById(8L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.obtener(8L)).hasMessageContaining("404");
    }
}
