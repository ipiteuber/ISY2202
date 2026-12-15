package com.duoc.gamerzone.web;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.SesionExpiradaException;
import com.duoc.gamerzone.web.api.dto.ComentarioDto;
import com.duoc.gamerzone.web.api.dto.Comunidad;
import com.duoc.gamerzone.web.api.dto.EventoDetalle;
import com.duoc.gamerzone.web.api.dto.MediaDto;
import com.duoc.gamerzone.web.api.dto.EventoResumen;
import com.duoc.gamerzone.web.api.dto.FiltrosDto;
import com.duoc.gamerzone.web.api.dto.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GamerzoneWebApplicationTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ApiClient apiClient;

    private final EventoResumen resumen = new EventoResumen(1L, "Copa Andina", "Valorant", "Torneo", "PRESENCIAL",
            "Chile", "Santiago", LocalDateTime.of(2027, 1, 1, 10, 0), "copa-valorant-1.svg", true);

    private final EventoDetalle detalle = new EventoDetalle(1L, "Copa Andina", "desc", "Valorant",
            "Torneo", "PRESENCIAL", "Chile", "Santiago", "Av. Matta 1250", null,
            LocalDateTime.of(2027, 1, 1, 10, 0), "Liga", "Mayores de 16", "Gratis", 32,
            true, true, false, "Metro", List.of("Expositor"), List.of("copa-valorant-1.svg"), 10, "gamer1",
            new Comunidad(List.of(new MediaDto(7L, "FOTO"), new MediaDto(8L, "VIDEO")),
                    List.of(new ComentarioDto(3L, "gamer2", "<b>Hola</b>", LocalDateTime.of(2026, 11, 1, 10, 0), "PUBLICADO", null)),
                    4.5, 2, 5, 1));

    @BeforeEach
    void datosApi() {
        when(apiClient.recientes(anyInt())).thenReturn(List.of(resumen));
        when(apiClient.populares(anyInt())).thenReturn(List.of(resumen));
        when(apiClient.banners()).thenReturn(List.of());
        when(apiClient.buscar(anyMap())).thenReturn(List.of(resumen));
        when(apiClient.filtros()).thenReturn(new FiltrosDto(List.of("Torneo"), List.of("Valorant"),
                List.of("Chile"), List.of("Santiago"), List.of("PRESENCIAL", "ONLINE")));
        when(apiClient.detalle(anyLong())).thenReturn(detalle);
    }

    @Test
    void paginasPublicasSinLogin() throws Exception {
        mvc.perform(get("/home")).andExpect(status().isOk());
        mvc.perform(get("/buscar").param("modalidad", "ONLINE")).andExpect(status().isOk());
        mvc.perform(get("/registro")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/img/eventos/copa-valorant-1.svg")).andExpect(status().isOk());
    }

    @Test
    void paginasPrivadasRedirigenAlLogin() throws Exception {
        mvc.perform(get("/evento/1")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/perfil")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/publicar")).andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void usuarioPublicaEventoYVeBotonEliminarEnLosSuyos() throws Exception {
        mvc.perform(get("/publicar"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Marcar como destacado"))));
        when(apiClient.crearEvento(anyMap())).thenReturn(detalle);
        mvc.perform(post("/publicar").with(csrf())
                        .param("nombre", "Copa Andina").param("descripcion", "desc").param("videojuego", "Valorant")
                        .param("categoria", "Torneo").param("modalidad", "PRESENCIAL").param("pais", "Chile")
                        .param("ciudad", "Santiago").param("fechaHora", "2030-01-01T10:00")
                        .param("organizador", "Liga").param("requisitos", "Ninguno").param("inscripcion", "Gratis"))
                .andExpect(redirectedUrl("/evento/1"));
        mvc.perform(get("/evento/1")).andExpect(content().string(containsString("Eliminar evento")));
    }

    @Test
    @WithMockUser(username = "gamer2", roles = "USER")
    void otroUsuarioNoVeBotonEliminar() throws Exception {
        mvc.perform(get("/evento/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Publicado por")))
                .andExpect(content().string(not(containsString("Eliminar evento"))));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void usuarioNormalVeDetallePeroNoAdmin() throws Exception {
        mvc.perform(get("/evento/1")).andExpect(status().isOk());
        mvc.perform(get("/admin")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminEntraAlPanel() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isOk());
    }

    @Test
    void loginUsaLaApiYAsignaElRol() throws Exception {
        when(apiClient.login(anyString(), anyString())).thenAnswer(inv ->
                "Admin2026".equals(inv.getArgument(1)) && "admin".equals(inv.getArgument(0))
                        ? Optional.of(new LoginResponse("jwt-de-prueba", "Bearer", "admin", "ADMIN", Instant.now().plusSeconds(3600)))
                        : Optional.empty());

        mvc.perform(formLogin().user("admin").password("Admin2026"))
                .andExpect(authenticated().withUsername("admin").withRoles("ADMIN"));
        mvc.perform(formLogin().user("admin").password("mala"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @WithMockUser(username = "gamer1")
    void tokenVencidoCierraSesion() throws Exception {
        when(apiClient.detalle(anyLong())).thenThrow(new SesionExpiradaException());
        mvc.perform(get("/evento/1")).andExpect(redirectedUrl("/login?expirada"));
    }

    @Test
    void formularioSinCsrfEsRechazado() throws Exception {
        mvc.perform(post("/registro").param("nombre", "x")).andExpect(status().isForbidden());
        mvc.perform(post("/registro").with(csrf()).param("nombre", "")).andExpect(status().isOk());
    }

    @Test
    void usuarioBloqueadoVeMensajeEnElLogin() throws Exception {
        when(apiClient.login(anyString(), anyString()))
                .thenThrow(new ApiException(429, "Demasiados intentos fallidos", Map.of()));
        mvc.perform(formLogin().user("gamer1").password("mala"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?bloqueado"));
    }


    @Test
    @WithMockUser(username = "gamer2", roles = "USER")
    void detalleMuestraComunidadYEscapaComentarios() throws Exception {
        mvc.perform(get("/evento/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Comentarios (1)")))
                .andExpect(content().string(containsString("&lt;b&gt;Hola&lt;/b&gt;")))
                .andExpect(content().string(containsString("/media/8\"")))
                .andExpect(content().string(containsString("https://wa.me/?text=")))
                .andExpect(content().string(containsString("Tu valoración: 5")))
                // gamer2 no es el autor: No ve el formulario para subir archivos
                .andExpect(content().string(not(containsString("multipart/form-data"))));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void autorSubeArchivoYComenta() throws Exception {
        mvc.perform(get("/evento/1")).andExpect(content().string(containsString("multipart/form-data")));
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47};
        mvc.perform(multipart("/evento/1/media").file(new MockMultipartFile("archivo", "f.png", "image/png", png)).with(csrf()))
                .andExpect(redirectedUrl("/evento/1"));
        verify(apiClient).subirMedia(eq(1L), any());
        mvc.perform(multipart("/evento/1/media").file(new MockMultipartFile("archivo", "f.png", "image/png", png)))
                .andExpect(status().isForbidden());

        mvc.perform(post("/evento/1/comentarios").with(csrf()).param("texto", "Buen evento"))
                .andExpect(redirectedUrl("/evento/1"));
        verify(apiClient).comentar(1L, "Buen evento");
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void errorDeLaApiSeMuestraEnElDetalle() throws Exception {
        org.mockito.Mockito.doThrow(new ApiException(400, "Datos inválidos", Map.of("estrellas", "Elige de 1 a 5 estrellas")))
                .when(apiClient).valorar(1L, null);
        mvc.perform(post("/evento/1/valorar").with(csrf()))
                .andExpect(redirectedUrl("/evento/1"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attribute("error", "Elige de 1 a 5 estrellas"));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void mediaPasaPorElSitio() throws Exception {
        when(apiClient.media(7L)).thenReturn(ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.IMAGE_PNG).body(new byte[]{1, 2, 3}));
        mvc.perform(get("/media/7"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void mediaRequiereSesion() throws Exception {
        mvc.perform(get("/media/7")).andExpect(redirectedUrl("/login"));
    }


    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void accionesDeComunidadVuelvenAlDetalle() throws Exception {
        mvc.perform(post("/evento/1/media/7/eliminar").with(csrf())).andExpect(redirectedUrl("/evento/1"));
        verify(apiClient).eliminarMedia(7L);
        mvc.perform(post("/evento/1/comentarios/3/eliminar").with(csrf())).andExpect(redirectedUrl("/evento/1"));
        verify(apiClient).eliminarComentario(3L);
        mvc.perform(post("/evento/1/compartir").with(csrf()).param("mensaje", "Vamos")).andExpect(redirectedUrl("/evento/1"));
        verify(apiClient).compartir(1L, "Vamos");
        mvc.perform(post("/evento/1/valorar").with(csrf()).param("estrellas", "4")).andExpect(redirectedUrl("/evento/1"));
        verify(apiClient).valorar(1L, 4);
        // Archivo vacio: No se llama a la API y se muestra un error
        mvc.perform(multipart("/evento/1/media").file(new MockMultipartFile("archivo", "v.png", "image/png", new byte[0])).with(csrf()))
                .andExpect(redirectedUrl("/evento/1"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attribute("error", "Selecciona una foto o un video"));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void perfilMuestraLosEventosCompartidos() throws Exception {
        when(apiClient.perfil()).thenReturn(new com.duoc.gamerzone.web.api.dto.PerfilDto("gamer1", "Camila", "c@test.cl", "USER",
                "gamer1", "avatar-1.svg", List.of(), true, true, false));
        when(apiClient.opcionesPerfil()).thenReturn(Map.of("juegos", List.of("Valorant"), "avatares", List.of("avatar-1.svg")));
        when(apiClient.misCompartidos()).thenReturn(List.of(new com.duoc.gamerzone.web.api.dto.CompartidoDto(
                1L, "Copa Andina", "gamer1", "Vamos", LocalDateTime.of(2026, 11, 20, 10, 0))));
        mvc.perform(get("/perfil"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Eventos que compartiste")))
                .andExpect(content().string(containsString("Copa Andina")));
    }

    @Test
    void archivoMuyGrandeMuestraMensaje() {
        var handler = new com.duoc.gamerzone.web.controller.ErroresWebHandler();
        var res = new org.springframework.mock.web.MockHttpServletResponse();
        var vista = handler.archivoGrande(res);
        org.junit.jupiter.api.Assertions.assertEquals(413, res.getStatus());
        org.junit.jupiter.api.Assertions.assertTrue(String.valueOf(vista.getModel().get("mensaje")).contains("7 MB"));
    }


    @Test
    void registroValidaYMuestraErroresDeLaApi() throws Exception {
        mvc.perform(post("/registro").with(csrf()).param("nombre", "Ana").param("username", "ana_test")
                        .param("email", "ana@test.cl").param("password", "Clave2026").param("confirmarPassword", "Otra2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Las contraseñas no coinciden")));

        mvc.perform(post("/registro").with(csrf()).param("nombre", "Ana").param("username", "ana_test")
                        .param("email", "ana@test.cl").param("password", "Clave2026").param("confirmarPassword", "Clave2026"))
                .andExpect(redirectedUrl("/login"));

        org.mockito.Mockito.doThrow(new ApiException(409, "Datos inválidos", Map.of("username", "Ese usuario ya existe")))
                .when(apiClient).registrar(anyMap());
        mvc.perform(post("/registro").with(csrf()).param("nombre", "Ana").param("username", "ana_test")
                        .param("email", "ana@test.cl").param("password", "Clave2026").param("confirmarPassword", "Clave2026"))
                .andExpect(content().string(containsString("Ese usuario ya existe")));

        org.mockito.Mockito.doThrow(new ApiException(500, "Error al comunicarse con la API", Map.of()))
                .when(apiClient).registrar(anyMap());
        mvc.perform(post("/registro").with(csrf()).param("nombre", "Ana").param("username", "ana_test")
                        .param("email", "ana@test.cl").param("password", "Clave2026").param("confirmarPassword", "Clave2026"))
                .andExpect(content().string(containsString("Error al comunicarse con la API")));
    }

    private void mockPerfil() {
        when(apiClient.perfil()).thenReturn(new com.duoc.gamerzone.web.api.dto.PerfilDto("gamer1", "Camila", "c@test.cl", "USER",
                "gamer1", "avatar-1.svg", List.of(), true, true, false));
        when(apiClient.opcionesPerfil()).thenReturn(Map.of("juegos", List.of("Valorant"), "avatares", List.of("avatar-1.svg")));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void perfilSeGuardaOMuestraErrores() throws Exception {
        mockPerfil();
        mvc.perform(post("/perfil").with(csrf()).param("nombreJugador", "Cami").param("avatar", "avatar-2.svg")
                        .param("juegos", "Valorant").param("notificarEmail", "true"))
                .andExpect(redirectedUrl("/perfil"));
        verify(apiClient).actualizarPerfil(anyMap());

        mvc.perform(post("/perfil").with(csrf()).param("nombreJugador", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Elige un nombre de jugador")));

        when(apiClient.actualizarPerfil(anyMap())).thenThrow(new ApiException(400, "No se pudo guardar", Map.of()));
        mvc.perform(post("/perfil").with(csrf()).param("nombreJugador", "Cami"))
                .andExpect(content().string(containsString("No se pudo guardar")));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void publicarMuestraErroresDeValidacionYDeLaApi() throws Exception {
        mvc.perform(post("/publicar").with(csrf()).param("nombre", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Obligatorio")));

        when(apiClient.crearEvento(anyMap())).thenThrow(
                new ApiException(400, "Datos inválidos", Map.of("ciudad", "Ciudad no válida", "otro", "Revisa los datos")));
        mvc.perform(post("/publicar").with(csrf())
                        .param("nombre", "Copa").param("descripcion", "d").param("videojuego", "V")
                        .param("categoria", "Torneo").param("modalidad", "PRESENCIAL").param("pais", "Chile")
                        .param("ciudad", "X").param("fechaHora", "2030-01-01T10:00").param("organizador", "o")
                        .param("requisitos", "r").param("inscripcion", "i").param("fotos", "copa-lol-1.svg\nspeedrun-1.svg"))
                .andExpect(content().string(containsString("Ciudad no válida")))
                .andExpect(content().string(containsString("Revisa los datos")));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminEliminaEventos() throws Exception {
        mvc.perform(post("/admin/eventos/1/eliminar").with(csrf())).andExpect(redirectedUrl("/admin"));
        verify(apiClient).eliminarEvento(1L);
        mvc.perform(post("/evento/1/eliminar").with(csrf())).andExpect(redirectedUrl("/buscar"));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void inicioConSesionMuestraCompartidos() throws Exception {
        when(apiClient.compartidosRecientes(anyInt())).thenReturn(List.of(new com.duoc.gamerzone.web.api.dto.CompartidoDto(
                1L, "Copa Andina", "gamer2", "Vamos", LocalDateTime.of(2026, 11, 20, 10, 0))));
        mvc.perform(get("/home"))
                .andExpect(content().string(containsString("Compartidos por la comunidad")))
                .andExpect(content().string(containsString("gamer2")));
    }

    @Test
    void paginasIncluyenCabecerasDeSeguridad() throws Exception {
        mvc.perform(get("/home"))
                .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                .andExpect(header().string("Cross-Origin-Opener-Policy", "same-origin"))
                .andExpect(header().string("Cross-Origin-Embedder-Policy", "require-corp"))
                .andExpect(header().exists("Permissions-Policy"))
                .andExpect(header().exists("Referrer-Policy"))
                // Sin estilos ni eventos en linea
                .andExpect(content().string(not(containsString("style=\""))))
                .andExpect(content().string(not(containsString("onsubmit"))));
    }
}
