package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.BannerDto;
import com.duoc.gamerzone.api.dto.MarcaDto;
import com.duoc.gamerzone.api.dto.MarcaRequest;
import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.BannerRepository;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Marcas y publicidad: la empresa gestiona las suyas y el administrador puede desactivar cualquiera
@Service
public class MarcaService {

    static final int MAX_MARCAS = 10;
    private static final String NO_ENCONTRADA = "Marca no encontrada";

    private final BannerRepository bannerRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;

    public MarcaService(BannerRepository bannerRepository, EventoRepository eventoRepository,
                        UsuarioRepository usuarioRepository) {
        this.bannerRepository = bannerRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<BannerDto> enSeccion(Seccion seccion) {
        return bannerRepository.activosEnSeccion(seccion).stream().map(BannerDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<BannerDto> enEvento(Long eventoId) {
        return bannerRepository.activosEnEvento(eventoId).stream().map(BannerDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<MarcaDto> deEmpresa(String username) {
        return bannerRepository.findByEmpresaUsernameOrderByIdAsc(username).stream().map(MarcaDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<MarcaDto> todas() {
        return bannerRepository.findAllByOrderByIdAsc().stream().map(MarcaDto::de).toList();
    }

    @Transactional
    public MarcaDto crear(MarcaRequest r, String username) {
        if (bannerRepository.countByEmpresaUsername(username) >= MAX_MARCAS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Puedes tener hasta " + MAX_MARCAS + " marcas");
        }
        Usuario empresa = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        Banner b = new Banner(r.marca().trim(), r.slogan().trim(), r.color());
        b.setEmpresa(empresa);
        aplicar(b, r);
        return MarcaDto.de(bannerRepository.save(b));
    }

    @Transactional
    public MarcaDto actualizar(Long id, MarcaRequest r, String username) {
        Banner b = propia(id, username);
        b.setMarca(r.marca().trim());
        b.setSlogan(r.slogan().trim());
        b.setColor(r.color());
        aplicar(b, r);
        return MarcaDto.de(b);
    }

    // La empresa solo cambia sus marcas; el administrador cualquiera
    @Transactional
    public MarcaDto cambiarActivo(Long id, boolean activo, String username, boolean esAdmin) {
        Banner b = esAdmin ? buscar(id) : propia(id, username);
        b.setActivo(activo);
        return MarcaDto.de(b);
    }

    private void aplicar(Banner b, MarcaRequest r) {
        Set<Evento> eventos = new HashSet<>(eventoRepository.findAllById(r.eventos()));
        if (eventos.size() != new HashSet<>(r.eventos()).size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno de los eventos elegidos no existe");
        }
        b.setSecciones(r.secciones());
        b.setEventos(eventos);
    }

    // Si la marca es de otra empresa responde 404 para no revelar que existe
    private Banner propia(Long id, String username) {
        Banner b = buscar(id);
        if (b.getEmpresa() == null || !b.getEmpresa().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, NO_ENCONTRADA);
        }
        return b;
    }

    private Banner buscar(Long id) {
        return bannerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NO_ENCONTRADA));
    }
}
