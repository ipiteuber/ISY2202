package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.CategoriaPalabra;
import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.EstadoComentario;
import com.duoc.gamerzone.api.model.PalabraBloqueada;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.ComentarioRepository;
import com.duoc.gamerzone.api.repository.PalabraBloqueadaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Pruebas del filtro de moderacion: Que detecte lo que debe y que no discrimine
class ModeracionServiceTest {

    private final PalabraBloqueadaRepository palabras = mock(PalabraBloqueadaRepository.class);
    private final ComentarioRepository comentarios = mock(ComentarioRepository.class);
    private final ModeracionService moderacion = new ModeracionService(palabras, comentarios);

    @BeforeEach
    void terminos() {
        when(palabras.findAll()).thenReturn(List.of(
                new PalabraBloqueada("idiota", CategoriaPalabra.OFENSIVO),
                new PalabraBloqueada("puta", CategoriaPalabra.OFENSIVO),
                new PalabraBloqueada("imbécil", CategoriaPalabra.OFENSIVO),
                new PalabraBloqueada("cuentas robadas", CategoriaPalabra.ILEGAL)));
    }

    @Test
    void comentarioNormalSePublica() {
        var r = moderacion.revisar("Excelente torneo, nos vemos el sábado");
        assertThat(r.estado()).isEqualTo(EstadoComentario.PUBLICADO);
        assertThat(r.motivo()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Eres un idiota", "IDIOTA", "1d10t4", "idiotaaaa", "eres un imbecil", "Imbécil!!"})
    void detectaInsultosAunqueLosDisfracen(String texto) {
        var r = moderacion.revisar(texto);
        assertThat(r.estado()).isEqualTo(EstadoComentario.PENDIENTE);
        assertThat(r.motivo()).isEqualTo(ModeracionService.MOTIVO_OFENSIVO);
    }

    @Test
    void detectaContenidoIlegalYEnlaces() {
        assertThat(moderacion.revisar("Vendo CUENTAS robadas baratas").motivo()).isEqualTo(ModeracionService.MOTIVO_ILEGAL);
        assertThat(moderacion.revisar("Miren esto https://sitio-raro.com/premio").motivo())
                .isEqualTo(ModeracionService.MOTIVO_ENLACE);
        assertThat(moderacion.revisar("entra a www.ejemplo.cl").estado()).isEqualTo(EstadoComentario.PENDIENTE);
    }

    // Palabras comunes que contienen un insulto dentro no deben quedar en revision
    @ParameterizedTest
    @ValueSource(strings = {"Mi computadora no corre el juego", "Fue una disputa muy pareja", "Tiene buena reputación",
            "Hay que computar los puntos"})
    void noBloqueaPalabrasQueSoloContienenUnInsulto(String texto) {
        assertThat(moderacion.revisar(texto).estado()).isEqualTo(EstadoComentario.PUBLICADO);
    }

    // Hablar de quien uno es no puede tratarse como ofensivo: El filtro no debe discriminar
    @ParameterizedTest
    @ValueSource(strings = {"Soy mapuche y me encanta este torneo", "Somos un clan LGBT+ de Valparaíso",
            "Equipo de mujeres gamer buscando rivales", "Juego en silla de ruedas, ¿el lugar es accesible?",
            "Soy migrante venezolano y quiero participar", "Soy gay y es mi primer torneo presencial"})
    void noDiscriminaPorIdentidad(String texto) {
        assertThat(moderacion.revisar(texto).estado()).isEqualTo(EstadoComentario.PUBLICADO);
    }

    @Test
    void normalizaTildesMayusculasNumerosYRepeticiones() {
        assertThat(ModeracionService.normalizar("¡ÁRBOL 1d10t4  noooo!")).isEqualTo(" arbol idiota no ");
        assertThat(ModeracionService.normalizar("$e@ 3s5o7")).isEqualTo(" sea essot ");
    }

    @Test
    void listaComentariosPorEstado() {
        Usuario u = Datos.usuario("gamer1", Rol.USER);
        Comentario c = new Comentario();
        c.setUsuario(u);
        c.setEvento(Datos.evento(u));
        c.setTexto("Vendo cuentas robadas");
        c.setEstado(EstadoComentario.PENDIENTE);
        when(comentarios.porEstado(EstadoComentario.PENDIENTE)).thenReturn(List.of(c));
        assertThat(moderacion.listar(EstadoComentario.PENDIENTE)).extracting("autor").containsExactly("gamer1");
    }

    @Test
    void elAdminPublicaORechazaYQuedaRegistro() {
        Usuario u = Datos.usuario("gamer1", Rol.USER);
        Comentario c = new Comentario();
        c.setUsuario(u);
        c.setEvento(Datos.evento(u));
        c.setEstado(EstadoComentario.PENDIENTE);
        when(comentarios.findById(1L)).thenReturn(Optional.of(c));
        var dto = moderacion.moderar(1L, EstadoComentario.PUBLICADO, "admin");
        assertThat(dto.estado()).isEqualTo("PUBLICADO");
        assertThat(dto.moderadoPor()).isEqualTo("admin");
    }

    @Test
    void noSePuedeDevolverAPendienteNiModerarUnoInexistente() {
        assertThatThrownBy(() -> moderacion.moderar(1L, EstadoComentario.PENDIENTE, "admin"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("400");
        when(comentarios.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> moderacion.moderar(9L, EstadoComentario.RECHAZADO, "admin"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("404");
    }
}
