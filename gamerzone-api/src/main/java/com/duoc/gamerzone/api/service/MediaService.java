package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.MediaDto;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Media;
import com.duoc.gamerzone.api.model.TipoMedia;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.MediaRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

// Servicio de fotos y videos de los eventos
@Service
public class MediaService {

    public static final int MAX_FOTO = 2 * 1024 * 1024;
    public static final int MAX_VIDEO = 20 * 1024 * 1024;
    public static final int MAX_POR_EVENTO = 10;

    private final MediaRepository mediaRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;

    public MediaService(MediaRepository mediaRepository, EventoRepository eventoRepository,
                        UsuarioRepository usuarioRepository) {
        this.mediaRepository = mediaRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public MediaDto subir(Long eventoId, MultipartFile archivo, String username, boolean esAdmin) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento no encontrado"));
        if (!evento.puedeEditar(username, esAdmin)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el autor o un administrador puede agregar fotos y videos");
        }
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un archivo");
        }
        if (mediaRepository.countByEventoId(eventoId) >= MAX_POR_EVENTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El evento ya tiene el máximo de 10 fotos y videos");
        }

        byte[] datos = leer(archivo);
        Formato formato = detectar(datos).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Solo se permiten fotos JPG o PNG y videos MP4 o WebM"));
        int maximo = formato.tipo() == TipoMedia.FOTO ? MAX_FOTO : MAX_VIDEO;
        if (datos.length > maximo) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Las fotos pueden pesar hasta 2 MB y los videos hasta 20 MB");
        }

        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Media media = new Media();
        media.setEvento(evento);
        media.setTipo(formato.tipo());
        media.setContentType(formato.contentType());
        media.setDatos(datos);
        media.setTamano(datos.length);
        media.setSubidoPor(usuario);
        Media guardada = mediaRepository.save(media);
        return new MediaDto(guardada.getId(), guardada.getTipo());
    }

    @Transactional(readOnly = true)
    public Media obtener(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Archivo no encontrado"));
    }

    @Transactional
    public void eliminar(Long id, String username, boolean esAdmin) {
        Media media = obtener(id);
        if (!media.getEvento().puedeEditar(username, esAdmin)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el autor o un administrador puede eliminar fotos y videos");
        }
        mediaRepository.delete(media);
    }

    private static byte[] leer(MultipartFile archivo) {
        try {
            return archivo.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer el archivo");
        }
    }

    // Se revisan los primeros bytes del archivo, la extension y el Content-Type se pueden falsificar
    static Optional<Formato> detectar(byte[] d) {
        if (empieza(d, 0, 0xFF, 0xD8, 0xFF)) {
            return Optional.of(new Formato(TipoMedia.FOTO, "image/jpeg"));
        }
        if (empieza(d, 0, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) {
            return Optional.of(new Formato(TipoMedia.FOTO, "image/png"));
        }
        if (d.length > 12 && Arrays.equals(Arrays.copyOfRange(d, 4, 8), "ftyp".getBytes(StandardCharsets.US_ASCII))) {
            return Optional.of(new Formato(TipoMedia.VIDEO, "video/mp4"));
        }
        if (empieza(d, 0, 0x1A, 0x45, 0xDF, 0xA3)) {
            return Optional.of(new Formato(TipoMedia.VIDEO, "video/webm"));
        }
        return Optional.empty();
    }

    private static boolean empieza(byte[] d, int desde, int... firma) {
        if (d.length < desde + firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if ((d[desde + i] & 0xFF) != firma[i]) {
                return false;
            }
        }
        return true;
    }

    record Formato(TipoMedia tipo, String contentType) {
    }
}
