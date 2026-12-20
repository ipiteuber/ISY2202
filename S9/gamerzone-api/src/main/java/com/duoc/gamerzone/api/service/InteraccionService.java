package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.ComentarioDto;
import com.duoc.gamerzone.api.dto.CompartidoDto;
import com.duoc.gamerzone.api.dto.Interacciones;
import com.duoc.gamerzone.api.dto.ValoracionDto;
import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.Compartido;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.model.Valoracion;
import com.duoc.gamerzone.api.repository.ComentarioRepository;
import com.duoc.gamerzone.api.repository.CompartidoRepository;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.MediaRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import com.duoc.gamerzone.api.repository.ValoracionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Comentarios, valoraciones y eventos compartidos
@Service
public class InteraccionService {

    private static final int MAX_COMPARTIDOS = 20;

    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MediaRepository mediaRepository;
    private final ComentarioRepository comentarioRepository;
    private final ValoracionRepository valoracionRepository;
    private final CompartidoRepository compartidoRepository;
    private final ModeracionService moderacionService;

    public InteraccionService(EventoRepository eventoRepository, UsuarioRepository usuarioRepository,
                              MediaRepository mediaRepository, ComentarioRepository comentarioRepository,
                              ValoracionRepository valoracionRepository, CompartidoRepository compartidoRepository,
                              ModeracionService moderacionService) {
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.mediaRepository = mediaRepository;
        this.comentarioRepository = comentarioRepository;
        this.valoracionRepository = valoracionRepository;
        this.compartidoRepository = compartidoRepository;
        this.moderacionService = moderacionService;
    }

    @Transactional(readOnly = true)
    public Interacciones de(Long eventoId, String username) {
        Integer mia = valoracionRepository.findByEventoIdAndUsuarioUsername(eventoId, username)
                .map(Valoracion::getEstrellas).orElse(null);
        return new Interacciones(mediaRepository.listar(eventoId),
                comentarioRepository.visibles(eventoId, username).stream().map(ComentarioDto::de).toList(),
                promedio(eventoId), valoracionRepository.countByEventoId(eventoId), mia,
                compartidoRepository.countByEventoId(eventoId));
    }

    @Transactional
    public ComentarioDto comentar(Long eventoId, String username, String texto) {
        Comentario c = new Comentario();
        c.setEvento(evento(eventoId));
        c.setUsuario(usuario(username));
        c.setTexto(texto.trim());
        ModeracionService.Revision revision = moderacionService.revisar(texto);
        c.setEstado(revision.estado());
        c.setMotivo(revision.motivo());
        return ComentarioDto.de(comentarioRepository.save(c));
    }

    @Transactional
    public void eliminarComentario(Long id, String username, boolean esAdmin) {
        Comentario c = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentario no encontrado"));
        if (!esAdmin && !c.getUsuario().getUsername().equalsIgnoreCase(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes eliminar tus propios comentarios");
        }
        comentarioRepository.delete(c);
    }

    // Si el usuario ya habia valorado, se actualiza su valoracion
    @Transactional
    public ValoracionDto valorar(Long eventoId, String username, int estrellas) {
        Evento evento = evento(eventoId);
        Valoracion v = valoracionRepository.findByEventoIdAndUsuarioUsername(eventoId, username).orElseGet(() -> {
            Valoracion nueva = new Valoracion();
            nueva.setEvento(evento);
            nueva.setUsuario(usuario(username));
            return nueva;
        });
        v.setEstrellas(estrellas);
        valoracionRepository.saveAndFlush(v);
        return new ValoracionDto(promedio(eventoId), valoracionRepository.countByEventoId(eventoId), estrellas);
    }

    @Transactional
    public CompartidoDto compartir(Long eventoId, String username, String mensaje) {
        Evento evento = evento(eventoId);
        Compartido c = compartidoRepository.findByEventoIdAndUsuarioUsername(eventoId, username).orElseGet(() -> {
            Compartido nuevo = new Compartido();
            nuevo.setEvento(evento);
            nuevo.setUsuario(usuario(username));
            return nuevo;
        });
        c.setMensaje(mensaje == null || mensaje.isBlank() ? null : mensaje.trim());
        return CompartidoDto.de(compartidoRepository.save(c));
    }

    @Transactional(readOnly = true)
    public List<CompartidoDto> recientes(int limite) {
        int cantidad = Math.max(1, Math.min(limite, MAX_COMPARTIDOS));
        return compartidoRepository.recientes(PageRequest.of(0, cantidad)).stream().map(CompartidoDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<CompartidoDto> deUsuario(String username) {
        return compartidoRepository.deUsuario(username).stream().map(CompartidoDto::de).toList();
    }

    // Antes de borrar un evento se borra todo lo que cuelga de el
    @Transactional
    public void borrarDeEvento(Long eventoId) {
        mediaRepository.borrarDeEvento(eventoId);
        comentarioRepository.borrarDeEvento(eventoId);
        valoracionRepository.borrarDeEvento(eventoId);
        compartidoRepository.borrarDeEvento(eventoId);
    }

    private double promedio(Long eventoId) {
        Double p = valoracionRepository.promedio(eventoId);
        return p == null ? 0 : Math.round(p * 10) / 10.0;
    }

    private Evento evento(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento no encontrado"));
    }

    private Usuario usuario(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
