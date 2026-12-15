package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.PerfilDto;
import com.duoc.gamerzone.api.dto.PerfilUpdate;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

// Servicio del perfil gamer
@Service
public class PerfilService {

    public static final List<String> JUEGOS = List.of(
            "League of Legends", "Valorant", "Counter-Strike 2", "Fortnite", "EA Sports FC",
            "Minecraft", "Street Fighter 6", "Rocket League", "Dota 2", "Pokémon");

    public static final List<String> AVATARES = List.of(
            "avatar-1.svg", "avatar-2.svg", "avatar-3.svg", "avatar-4.svg");

    private final UsuarioRepository usuarioRepository;

    public PerfilService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public PerfilDto obtener(String username) {
        return PerfilDto.de(buscar(username));
    }

    @Transactional
    public PerfilDto actualizar(String username, PerfilUpdate datos) {
        Usuario u = buscar(username);
        u.setNombreJugador(datos.nombreJugador().trim());
        u.setAvatar(AVATARES.contains(datos.avatar()) ? datos.avatar() : AVATARES.get(0));
        List<String> juegos = datos.juegos() == null ? List.of() : datos.juegos();
        u.setJuegos(new ArrayList<>(juegos.stream().filter(JUEGOS::contains).distinct().toList()));
        u.setNotificarEmail(Boolean.TRUE.equals(datos.notificarEmail()));
        u.setNotificarNuevosEventos(Boolean.TRUE.equals(datos.notificarNuevosEventos()));
        u.setNotificarRecordatorios(Boolean.TRUE.equals(datos.notificarRecordatorios()));
        return PerfilDto.de(u);
    }

    private Usuario buscar(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
