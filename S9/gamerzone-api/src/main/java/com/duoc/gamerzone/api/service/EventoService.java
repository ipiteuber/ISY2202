package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.EventoDetalle;
import com.duoc.gamerzone.api.dto.EventoRequest;
import com.duoc.gamerzone.api.dto.EventoResumen;
import com.duoc.gamerzone.api.dto.FiltrosDto;
import com.duoc.gamerzone.api.dto.Interacciones;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Modalidad;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

// Servicio de eventos (inicio, busqueda, detalle, publicacion y eliminacion)
@Service
public class EventoService {

    private static final int MAX_RESULTADOS = 12;

    private static final String NO_ENCONTRADO = "Evento no encontrado";

    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InteraccionService interaccionService;

    public EventoService(EventoRepository eventoRepository, UsuarioRepository usuarioRepository,
                         InteraccionService interaccionService) {
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.interaccionService = interaccionService;
    }

    @Transactional(readOnly = true)
    public List<EventoResumen> recientes(int limite) {
        return top(limite, Sort.by(Sort.Direction.DESC, "publicadoEn"));
    }

    @Transactional(readOnly = true)
    public List<EventoResumen> populares(int limite) {
        return top(limite, Sort.by(Sort.Direction.DESC, "visitas"));
    }

    private List<EventoResumen> top(int limite, Sort orden) {
        int cantidad = Math.max(1, Math.min(limite, MAX_RESULTADOS));
        return eventoRepository.findAll(PageRequest.of(0, cantidad, orden)).stream()
                .map(EventoResumen::de)
                .toList();
    }

    // Arma la consulta solo con los filtros que vengan
    @Transactional(readOnly = true)
    public List<EventoResumen> buscar(String nombre, String videojuego, String categoria, String pais,
                                      String ciudad, LocalDate desde, Modalidad modalidad) {
        Specification<Evento> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (tieneTexto(nombre)) {
                filtros.add(cb.like(cb.lower(root.get("nombre")), "%" + escaparLike(nombre.toLowerCase(Locale.ROOT)) + "%", '\\'));
            }
            if (tieneTexto(videojuego)) filtros.add(cb.equal(root.get("videojuego"), videojuego));
            if (tieneTexto(categoria)) filtros.add(cb.equal(root.get("categoria"), categoria));
            if (tieneTexto(pais)) filtros.add(cb.equal(root.get("pais"), pais));
            if (tieneTexto(ciudad)) filtros.add(cb.equal(root.get("ciudad"), ciudad));
            if (desde != null) filtros.add(cb.greaterThanOrEqualTo(root.get("fechaHora"), desde.atStartOfDay()));
            if (modalidad != null) filtros.add(cb.equal(root.get("modalidad"), modalidad));
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        return eventoRepository.findAll(spec, Sort.by("fechaHora")).stream()
                .map(EventoResumen::de)
                .toList();
    }

    @Transactional
    public EventoDetalle detalle(Long id, String username) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NO_ENCONTRADO));
        eventoRepository.sumarVisita(id);
        return EventoDetalle.de(evento, interaccionService.de(id, username));
    }

    @Transactional(readOnly = true)
    public FiltrosDto filtros() {
        return new FiltrosDto(eventoRepository.categorias(), eventoRepository.videojuegos(),
                eventoRepository.paises(), eventoRepository.ciudades(),
                Arrays.stream(Modalidad.values()).map(Enum::name).toList());
    }

    @Transactional
    public EventoDetalle crear(EventoRequest r, String username, boolean esAdmin) {
        Usuario autor = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Evento e = new Evento();
        e.setAutor(autor);
        e.setNombre(r.nombre().trim());
        e.setDescripcion(r.descripcion().trim());
        e.setVideojuego(r.videojuego().trim());
        e.setCategoria(r.categoria().trim());
        e.setModalidad(r.modalidad());
        e.setPais(r.pais().trim());
        e.setCiudad(r.ciudad().trim());
        e.setDireccion(vacioANull(r.direccion()));
        e.setEnlaceAcceso(vacioANull(r.enlaceAcceso()));
        e.setFechaHora(r.fechaHora());
        e.setOrganizador(r.organizador().trim());
        e.setRequisitos(r.requisitos().trim());
        e.setInscripcion(r.inscripcion().trim());
        e.setCupos(r.cupos());
        e.setEstacionamiento(Boolean.TRUE.equals(r.estacionamiento()));
        e.setComida(Boolean.TRUE.equals(r.comida()));
        e.setAlojamiento(Boolean.TRUE.equals(r.alojamiento()));
        e.setLocomocion(vacioANull(r.locomocion()));
        e.setExpositores(r.expositores() == null ? new ArrayList<>() : new ArrayList<>(r.expositores()));
        e.setFotos(r.fotos() == null ? new ArrayList<>() : new ArrayList<>(r.fotos()));
        // Solo el ADMIN puede destacar un evento en el inicio
        e.setDestacado(esAdmin && Boolean.TRUE.equals(r.destacado()));
        return EventoDetalle.de(eventoRepository.save(e), Interacciones.vacias());
    }

    @Transactional
    public void eliminar(Long id, String username, boolean esAdmin) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NO_ENCONTRADO));
        if (!evento.puedeEditar(username, esAdmin)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el autor o un administrador puede eliminar este evento");
        }
        interaccionService.borrarDeEvento(id);
        eventoRepository.delete(evento);
    }

    private static boolean tieneTexto(String s) {
        return s != null && !s.isBlank();
    }

    private static String vacioANull(String s) {
        return tieneTexto(s) ? s.trim() : null;
    }

    // Escapa % y _ para que no funcionen como comodines en el LIKE
    private static String escaparLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
