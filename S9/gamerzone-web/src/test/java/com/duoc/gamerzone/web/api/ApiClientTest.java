package com.duoc.gamerzone.web.api;

import com.duoc.gamerzone.web.security.TokenApi;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Prueba el cliente contra un servidor HTTP local que imita a la API
class ApiClientTest {

    private HttpServer servidor;
    private ApiClient api;
    private final Map<String, String> ultimaPeticion = new ConcurrentHashMap<>();

    @BeforeEach
    void iniciar() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/api", this::responder);
        servidor.start();
        api = new ApiClient("http://127.0.0.1:" + servidor.getAddress().getPort() + "/api");

        var auth = new UsernamePasswordAuthenticationToken("gamer1", null, List.of());
        auth.setDetails(new TokenApi("jwt-de-prueba", Instant.now().plusSeconds(600), "refresh-1"));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void detener() {
        servidor.stop(0);
        SecurityContextHolder.clearContext();
    }

    private void responder(HttpExchange ex) throws IOException {
        String ruta = ex.getRequestURI().getPath();
        String metodo = ex.getRequestMethod();
        ultimaPeticion.put("metodo", metodo);
        ultimaPeticion.put("ruta", ruta);
        ultimaPeticion.put("auth", String.valueOf(ex.getRequestHeaders().getFirst("Authorization")));
        ultimaPeticion.put("tipo", String.valueOf(ex.getRequestHeaders().getFirst("Content-Type")));
        byte[] recibido = ex.getRequestBody().readAllBytes();

        String evento = "{\"id\":1,\"nombre\":\"Copa\",\"descripcion\":\"d\",\"videojuego\":\"V\",\"categoria\":\"Torneo\","
                + "\"modalidad\":\"ONLINE\",\"pais\":\"Chile\",\"ciudad\":\"Santiago\",\"fechaHora\":\"2030-01-01T10:00:00\","
                + "\"organizador\":\"o\",\"requisitos\":\"r\",\"inscripcion\":\"i\",\"estacionamiento\":false,\"comida\":false,"
                + "\"alojamiento\":false,\"expositores\":[],\"fotos\":[],\"visitas\":1,\"autor\":\"gamer1\","
                + "\"comunidad\":{\"media\":[],\"comentarios\":[],\"promedio\":0,\"totalValoraciones\":0,\"vecesCompartido\":0}}";
        String marca = "{\"id\":1,\"marca\":\"HyperByte\",\"slogan\":\"s\",\"color\":\"#7c3aed\",\"activo\":true,"
                + "\"empresa\":\"HyperByte SpA\",\"secciones\":[\"INICIO\"],\"eventos\":[{\"id\":1,\"nombre\":\"Copa\"}]}";
        String compartido = "[{\"eventoId\":1,\"evento\":\"Copa\",\"usuario\":\"gamer1\",\"mensaje\":\"Vamos\",\"fecha\":\"2026-11-20T10:00:00\"}]";

        int status = 200;
        String tipo = "application/json";
        byte[] cuerpo;
        if (ruta.equals("/api/media/7")) {
            tipo = "image/png";
            cuerpo = new byte[]{1, 2, 3};
        } else if (ruta.equals("/api/media/404")) {
            status = 404;
            cuerpo = "{\"status\":404,\"mensaje\":\"Archivo no encontrado\",\"errores\":{}}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/eventos/99/comentarios")) {
            status = 400;
            cuerpo = "{\"status\":400,\"mensaje\":\"Datos inválidos\",\"errores\":{\"texto\":\"Escribe un comentario\"}}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/eventos/98/valoracion")) {
            status = 401;
            cuerpo = new byte[0];
        } else if (ruta.equals("/api/eventos/97/compartir")) {
            status = 500;
            tipo = "text/plain";
            cuerpo = "error".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/auth/login") && !new String(recibido, StandardCharsets.UTF_8).contains("gamer1")) {
            String body = new String(recibido, StandardCharsets.UTF_8);
            status = body.contains("mala") ? 401 : body.contains("vacia") ? 400 : 500;
            cuerpo = "{\"status\":500,\"mensaje\":\"Error\",\"errores\":{}}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/auth/renovar")) {
            String body = new String(recibido, StandardCharsets.UTF_8);
            ultimaPeticion.put("renovar", body);
            status = body.contains("revocado") ? 401 : 200;
            cuerpo = ("{\"token\":\"jwt-nuevo\",\"tipo\":\"Bearer\",\"username\":\"gamer1\",\"rol\":\"USER\","
                    + "\"expiraEn\":\"2030-01-01T00:00:00Z\",\"refreshToken\":\"refresh-2\"}").getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/auth/logout")) {
            ultimaPeticion.put("logout", new String(recibido, StandardCharsets.UTF_8));
            status = 204;
            cuerpo = new byte[0];
        } else if (ruta.equals("/api/empresa/marcas") || ruta.equals("/api/admin/marcas")) {
            ultimaPeticion.put("body", new String(recibido, StandardCharsets.UTF_8));
            cuerpo = (metodo.equals("GET") ? "[" + marca + "]" : marca).getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/empresa/marcas/1")) {
            cuerpo = marca.getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/banners/evento/1")) {
            cuerpo = "[{\"marca\":\"HyperByte\",\"slogan\":\"s\",\"color\":\"#7c3aed\",\"empresa\":\"HyperByte SpA\"}]".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/admin/usuarios")) {
            cuerpo = "[{\"id\":1,\"username\":\"admin\",\"nombre\":\"A\",\"email\":\"a@t.cl\",\"rol\":\"ADMIN\",\"activo\":true}]".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/admin/comentarios")) {
            ultimaPeticion.put("query", String.valueOf(ex.getRequestURI().getQuery()));
            cuerpo = "[{\"id\":5,\"eventoId\":2,\"evento\":\"Copa\",\"autor\":\"gamer1\",\"texto\":\"x\",\"estado\":\"PENDIENTE\",\"motivo\":\"Contiene un enlace externo\"}]".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.startsWith("/api/admin/")) {
            ultimaPeticion.put("body", new String(recibido, StandardCharsets.UTF_8));
            cuerpo = "{}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/auth/login")) {
            String body = new String(recibido, StandardCharsets.UTF_8);
            ultimaPeticion.put("login", body);
            cuerpo = "{\"token\":\"t\",\"tipo\":\"Bearer\",\"username\":\"gamer1\",\"rol\":\"USER\",\"expiraEn\":\"2030-01-01T00:00:00Z\"}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/eventos/recientes") || ruta.equals("/api/eventos/populares")
                || ruta.equals("/api/eventos/buscar") || ruta.equals("/api/banners")) {
            ultimaPeticion.put("query", String.valueOf(ex.getRequestURI().getQuery()));
            cuerpo = "[]".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/eventos/filtros")) {
            cuerpo = "{\"categorias\":[],\"videojuegos\":[],\"paises\":[],\"ciudades\":[],\"modalidades\":[]}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/perfil/opciones")) {
            cuerpo = "{\"juegos\":[\"Valorant\"],\"avatares\":[]}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/perfil")) {
            cuerpo = "{\"username\":\"gamer1\",\"nombre\":\"Camila\",\"email\":\"c@t.cl\",\"rol\":\"USER\",\"nombreJugador\":\"g\",\"avatar\":\"avatar-1.svg\",\"juegos\":[],\"notificarEmail\":true,\"notificarNuevosEventos\":true,\"notificarRecordatorios\":false}".getBytes(StandardCharsets.UTF_8);
        } else if (ruta.startsWith("/api/compartidos") || ruta.equals("/api/perfil/compartidos")) {
            cuerpo = compartido.getBytes(StandardCharsets.UTF_8);
        } else if (ruta.equals("/api/eventos/1") || ruta.equals("/api/eventos")) {
            cuerpo = evento.getBytes(StandardCharsets.UTF_8);
        } else {
            status = metodo.equals("DELETE") ? 204 : 200;
            cuerpo = "{}".getBytes(StandardCharsets.UTF_8);
        }
        ex.getResponseHeaders().add("Content-Type", tipo);
        ex.sendResponseHeaders(status, status == 204 ? -1 : cuerpo.length);
        if (status != 204) {
            ex.getResponseBody().write(cuerpo);
        }
        ex.close();
    }

    @Test
    void enviaElTokenYLeeElDetalleConSuComunidad() {
        var detalle = api.detalle(1);
        assertEquals("gamer1", detalle.autor());
        assertEquals(0, detalle.comunidad().media().size());
        assertEquals("Bearer jwt-de-prueba", ultimaPeticion.get("auth"));
    }

    @Test
    void subeArchivosComoMultipart() {
        api.subirMedia(1, new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});
        assertEquals("/api/eventos/1/media", ultimaPeticion.get("ruta"));
        assertTrue(ultimaPeticion.get("tipo").startsWith("multipart/form-data"));
    }

    @Test
    void descargaYEliminaArchivos() {
        var archivo = api.media(7);
        assertEquals("image/png", String.valueOf(archivo.getHeaders().getContentType()));
        assertEquals(3, archivo.getBody().length);

        api.eliminarMedia(7);
        assertEquals("DELETE", ultimaPeticion.get("metodo"));
        assertEquals("/api/media/7", ultimaPeticion.get("ruta"));
    }

    @Test
    void comentaValoraYComparte() {
        api.comentar(1, "Buen evento");
        assertEquals("/api/eventos/1/comentarios", ultimaPeticion.get("ruta"));
        api.eliminarComentario(3);
        assertEquals("/api/comentarios/3", ultimaPeticion.get("ruta"));
        api.valorar(1, 5);
        assertEquals("PUT", ultimaPeticion.get("metodo"));
        api.compartir(1, "Vamos");
        assertEquals("/api/eventos/1/compartir", ultimaPeticion.get("ruta"));

        assertEquals("gamer1", api.compartidosRecientes(6).get(0).usuario());
        assertEquals("Copa", api.misCompartidos().get(0).evento());
    }

    @Test
    void convierteLosErroresDeLaApi() {
        ApiException noExiste = assertThrows(ApiException.class, () -> api.media(404));
        assertEquals(404, noExiste.getStatus());

        ApiException invalido = assertThrows(ApiException.class, () -> api.comentar(99, ""));
        assertEquals("Escribe un comentario", invalido.getErrores().get("texto"));

        assertThrows(SesionExpiradaException.class, () -> api.valorar(98, 3));

        ApiException interno = assertThrows(ApiException.class, () -> api.compartir(97, ""));
        assertEquals(500, interno.getStatus());
    }

    @Test
    void loginRegistroYConsultasPublicas() {
        assertEquals("gamer1", api.login("gamer1", "Gamer2026").orElseThrow().username());
        assertTrue(ultimaPeticion.get("login").contains("gamer1"));
        api.registrar(Map.of("username", "nuevo"));
        assertEquals("/api/auth/registro", ultimaPeticion.get("ruta"));
        assertEquals(0, api.recientes(4).size());
        assertEquals(0, api.populares(4).size());
        assertEquals(0, api.banners("BUSQUEDA").size());
        assertEquals("seccion=BUSQUEDA", ultimaPeticion.get("query"));
        assertEquals(0, api.filtros().categorias().size());
        api.buscar(Map.of("nombre", "copa", "pais", ""));
        assertEquals("nombre=copa", ultimaPeticion.get("query"));
    }

    @Test
    void perfilYEventosConToken() {
        assertEquals("Camila", api.perfil().nombre());
        assertEquals(1, api.opcionesPerfil().get("juegos").size());
        api.actualizarPerfil(Map.of("nombreJugador", "g"));
        assertEquals("PUT", ultimaPeticion.get("metodo"));
        assertEquals("gamer1", api.crearEvento(Map.of("nombre", "Copa")).autor());
        api.eliminarEvento(1);
        assertEquals("DELETE", ultimaPeticion.get("metodo"));
    }

    @Test
    void administraUsuariosYModeraComentarios() {
        assertTrue(api.usuarios().get(0).admin());
        api.cambiarRol(2, "ADMIN");
        assertEquals("/api/admin/usuarios/2/rol", ultimaPeticion.get("ruta"));
        assertEquals("PUT", ultimaPeticion.get("metodo"));
        api.cambiarRol(2, null);
        assertEquals("{\"rol\":\"\"}", ultimaPeticion.get("body"));
        api.cambiarActivo(2, false);
        assertEquals("{\"activo\":false}", ultimaPeticion.get("body"));

        assertEquals("Contiene un enlace externo", api.comentariosModeracion("PENDIENTE").get(0).motivo());
        assertEquals("estado=PENDIENTE", ultimaPeticion.get("query"));
        api.moderarComentario(5, "RECHAZADO");
        assertEquals("/api/admin/comentarios/5/estado", ultimaPeticion.get("ruta"));
        assertEquals("{\"estado\":\"RECHAZADO\"}", ultimaPeticion.get("body"));
    }

    @Test
    void loginFallidoSegunLoQueRespondeLaApi() {
        assertTrue(api.login("x", "mala").isEmpty());
        assertTrue(api.login("x", "vacia").isEmpty());
        assertEquals(500, assertThrows(ApiException.class, () -> api.login("x", "rota")).getStatus());
        servidor.stop(0);
        assertThrows(ApiNoDisponibleException.class, () -> api.login("gamer1", "Gamer2026"));
    }

    @Test
    void textosVaciosYFiltrosNulos() {
        api.comentar(1, null);
        api.compartir(1, null);
        assertEquals("/api/eventos/1/compartir", ultimaPeticion.get("ruta"));
        Map<String, String> filtros = new java.util.HashMap<>();
        filtros.put("ciudad", null);
        filtros.put("pais", "Chile");
        api.buscar(filtros);
        assertEquals("pais=Chile", ultimaPeticion.get("query"));
    }

    @Test
    void sesionSinTokenDeLaApi() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("gamer1", null, List.of()));
        assertThrows(SesionExpiradaException.class, () -> api.usuarios());
    }

    @Test
    void sinSesionNoLlamaALaApi() {
        SecurityContextHolder.clearContext();
        assertThrows(SesionExpiradaException.class, () -> api.misCompartidos());
    }

    @Test
    void apiCaidaSeInforma() {
        servidor.stop(0);
        assertThrows(ApiNoDisponibleException.class, () -> api.detalle(1));
    }

    @Test
    void renuevaElTokenCuandoEstaPorVencer() {
        var auth = new UsernamePasswordAuthenticationToken("gamer1", null, List.of());
        TokenApi token = new TokenApi("jwt-viejo", Instant.now().minusSeconds(1), "refresh-1");
        auth.setDetails(token);
        SecurityContextHolder.getContext().setAuthentication(auth);

        api.perfil();
        assertEquals("Bearer jwt-nuevo", ultimaPeticion.get("auth"));
        assertTrue(ultimaPeticion.get("renovar").contains("refresh-1"));
        assertEquals("refresh-2", token.refresh());
    }

    @Test
    void siLaApiRechazaLaRenovacionSeCierraLaSesion() {
        var auth = new UsernamePasswordAuthenticationToken("gamer1", null, List.of());
        auth.setDetails(new TokenApi("jwt-viejo", Instant.now().minusSeconds(1), "revocado"));
        SecurityContextHolder.getContext().setAuthentication(auth);
        assertThrows(SesionExpiradaException.class, () -> api.perfil());

        SecurityContextHolder.clearContext();
        assertThrows(SesionExpiradaException.class, () -> api.perfil());
    }

    @Test
    void cerrarSesionAnulaElRefreshToken() {
        api.cerrarSesion(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(ultimaPeticion.get("logout").contains("refresh-1"));

        ultimaPeticion.clear();
        api.cerrarSesion(null);
        api.cerrarSesion(new UsernamePasswordAuthenticationToken("x", null, List.of()));
        assertTrue(ultimaPeticion.isEmpty());
    }

    @Test
    void marcasDeEmpresaYAdmin() {
        assertEquals("HyperByte", api.misMarcas().get(0).marca());
        assertEquals(List.of(1L), api.misMarcas().get(0).idsEventos());
        api.crearMarca(Map.of("marca", "HyperByte"));
        assertEquals("POST", ultimaPeticion.get("metodo"));
        api.actualizarMarca(1, Map.of("marca", "HyperByte"));
        assertEquals("PUT", ultimaPeticion.get("metodo"));
        api.activarMarca(1, false);
        assertEquals("/api/empresa/marcas/1/activo", ultimaPeticion.get("ruta"));
        assertEquals("HyperByte SpA", api.todasLasMarcas().get(0).empresa());
        api.activarMarcaAdmin(1, true);
        assertEquals("/api/admin/marcas/1/activo", ultimaPeticion.get("ruta"));
        assertEquals("HyperByte SpA", api.bannersEvento(1).get(0).empresa());
    }
}
