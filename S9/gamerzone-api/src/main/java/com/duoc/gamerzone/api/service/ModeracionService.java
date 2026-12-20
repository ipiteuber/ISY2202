package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.ComentarioModeracionDto;
import com.duoc.gamerzone.api.model.CategoriaPalabra;
import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.EstadoComentario;
import com.duoc.gamerzone.api.model.PalabraBloqueada;
import com.duoc.gamerzone.api.repository.ComentarioRepository;
import com.duoc.gamerzone.api.repository.PalabraBloqueadaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

// Revisa los comentarios antes de publicarlos y permite al ADMIN aprobarlos o rechazarlos
@Service
public class ModeracionService {

    static final String MOTIVO_OFENSIVO = "Puede contener lenguaje ofensivo";
    static final String MOTIVO_ILEGAL = "Puede contener contenido ilegal";
    static final String MOTIVO_ENLACE = "Contiene un enlace externo";

    private static final Pattern ENLACE = Pattern.compile("(?i)(https?://|www\\.)\\S+");

    private final PalabraBloqueadaRepository palabraRepository;
    private final ComentarioRepository comentarioRepository;

    public ModeracionService(PalabraBloqueadaRepository palabraRepository, ComentarioRepository comentarioRepository) {
        this.palabraRepository = palabraRepository;
        this.comentarioRepository = comentarioRepository;
    }

    // Un comentario con un termino bloqueado o un enlace no se publica hasta que un ADMIN lo revise
    @Transactional(readOnly = true)
    public Revision revisar(String texto) {
        String normalizado = normalizar(texto);
        for (PalabraBloqueada p : palabraRepository.findAll()) {
            // Se compara la palabra completa: "computadora" no coincide con un insulto que tenga dentro
            if (normalizado.contains(normalizar(p.getTermino()))) {
                String motivo = p.getCategoria() == CategoriaPalabra.ILEGAL ? MOTIVO_ILEGAL : MOTIVO_OFENSIVO;
                return new Revision(EstadoComentario.PENDIENTE, motivo);
            }
        }
        if (ENLACE.matcher(texto).find()) {
            return new Revision(EstadoComentario.PENDIENTE, MOTIVO_ENLACE);
        }
        return new Revision(EstadoComentario.PUBLICADO, null);
    }

    @Transactional(readOnly = true)
    public List<ComentarioModeracionDto> listar(EstadoComentario estado) {
        return comentarioRepository.porEstado(estado).stream().map(ComentarioModeracionDto::de).toList();
    }

    @Transactional
    public ComentarioModeracionDto moderar(Long id, EstadoComentario estado, String administrador) {
        if (estado == EstadoComentario.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El comentario solo se puede publicar o rechazar");
        }
        Comentario c = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentario no encontrado"));
        c.moderar(estado, administrador);
        return ComentarioModeracionDto.de(c);
    }

    // Minusculas, sin tildes, numeros usados como letras (1d10t4) y letras repetidas (tontooo)
    static String normalizar(String texto) {
        String s = Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            sb.append(switch (c) {
                case '0' -> 'o';
                case '1' -> 'i';
                case '3' -> 'e';
                case '4', '@' -> 'a';
                case '5', '$' -> 's';
                case '7' -> 't';
                default -> c;
            });
        }
        String palabras = sb.toString().replaceAll("[^a-z]+", " ").replaceAll("([a-z])\\1{2,}", "$1").trim();
        return " " + palabras + " ";
    }

    public record Revision(EstadoComentario estado, String motivo) {
    }
}
