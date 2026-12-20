package com.duoc.gamerzone.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GamerzoneApiApplicationTests {

    @Autowired
    private MockMvc mvc;

    private String login(String user, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    void loginDevuelveTokenParaLosTresUsuarios() throws Exception {
        for (String[] u : new String[][]{{"admin", "Admin2026"}, {"gamer1", "Gamer2026"}, {"gamer2", "Gamer2026"}}) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"" + u[0] + "\",\"password\":\"" + u[1] + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andExpect(jsonPath("$.tipo").value("Bearer"));
        }
    }

    @Test
    void loginConClaveIncorrectaResponde401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"gamer1\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void apisPublicasSinToken() throws Exception {
        mvc.perform(get("/api/eventos/recientes")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(4)));
        mvc.perform(get("/api/eventos/populares")).andExpect(status().isOk());
        mvc.perform(get("/api/eventos/filtros")).andExpect(status().isOk());
        mvc.perform(get("/api/banners")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(4)));
        mvc.perform(get("/api/eventos/buscar").param("modalidad", "ONLINE").param("pais", "Chile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void busquedaNoInterpretaComodinesNiSql() throws Exception {
        mvc.perform(get("/api/eventos/buscar").param("nombre", "%"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/eventos/buscar").param("nombre", "' OR '1'='1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/eventos/buscar").param("nombre", "copa"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void detalleEsPrivado() throws Exception {
        mvc.perform(get("/api/eventos/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/eventos/1").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized());

        String token = login("gamer1", "Gamer2026");
        mvc.perform(get("/api/eventos/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requisitos").isNotEmpty())
                .andExpect(jsonPath("$.fotos", hasSize(2)))
                .andExpect(jsonPath("$.visitas", greaterThan(0)));
    }

    @Test
    void tokenAlteradoEsRechazado() throws Exception {
        String token = login("gamer1", "Gamer2026");
        // Se cambia un caracter de la firma
        String alterado = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");
        mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized());
    }

    private static final String EVENTO = """
            {"nombre":"Evento de prueba","descripcion":"Descripcion","videojuego":"Valorant","categoria":"Torneo",
             "modalidad":"ONLINE","pais":"Uruguay","ciudad":"Montevideo","enlaceAcceso":"https://example.com/x",
             "fechaHora":"2030-01-01T10:00:00","organizador":"Prueba","requisitos":"Ninguno",
             "inscripcion":"Gratis","fotos":["copa-lol-1.svg"],"destacado":true}
            """;

    private Integer crearEvento(String token) throws Exception {
        String creado = mvc.perform(post("/api/eventos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(EVENTO))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(creado, "$.id");
    }

    @Test
    void publicarEventoRequiereSesion() throws Exception {
        mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON).content(EVENTO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioPublicaYSoloElAutorOAdminEliminan() throws Exception {
        String gamer1 = login("gamer1", "Gamer2026");
        String gamer2 = login("gamer2", "Gamer2026");
        String admin = login("admin", "Admin2026");

        Integer id = crearEvento(gamer1);
        mvc.perform(get("/api/eventos/" + id).header("Authorization", "Bearer " + gamer2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autor").value("gamer1"));

        mvc.perform(delete("/api/eventos/" + id).header("Authorization", "Bearer " + gamer2))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/eventos/" + id).header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isNoContent());

        Integer otro = crearEvento(gamer1);
        mvc.perform(delete("/api/eventos/" + otro).header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/eventos/" + otro).header("Authorization", "Bearer " + admin))
                .andExpect(status().isNotFound());
    }

    @Test
    void soloAdminPuedeDestacarEventos() throws Exception {
        String gamer1 = login("gamer1", "Gamer2026");
        Integer id = crearEvento(gamer1);
        mvc.perform(get("/api/eventos/" + id).header("Authorization", "Bearer " + gamer1))
                .andExpect(jsonPath("$.autor").value("gamer1"));
        mvc.perform(get("/api/eventos/buscar").param("nombre", "Evento de prueba"))
                .andExpect(jsonPath("$[0].destacado").value(false));
        mvc.perform(delete("/api/eventos/" + id).header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isNoContent());
    }


    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0x0D};
    private static final byte[] MP4 = {0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2', 0, 0};

    @Test
    void autorSubeFotosYVideosYOtrosNo() throws Exception {
        String gamer1 = login("gamer1", "Gamer2026");
        String gamer2 = login("gamer2", "Gamer2026");
        Integer id = crearEvento(gamer1);

        String subida = mvc.perform(multipart("/api/eventos/" + id + "/media")
                        .file(new MockMultipartFile("archivo", "foto.png", "image/png", PNG))
                        .header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("FOTO"))
                .andReturn().getResponse().getContentAsString();
        Integer mediaId = JsonPath.read(subida, "$.id");

        mvc.perform(multipart("/api/eventos/" + id + "/media")
                        .file(new MockMultipartFile("archivo", "video.mp4", "video/mp4", MP4))
                        .header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("VIDEO"));

        mvc.perform(multipart("/api/eventos/" + id + "/media")
                        .file(new MockMultipartFile("archivo", "foto.png", "image/png", PNG))
                        .header("Authorization", "Bearer " + gamer2))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/media/" + mediaId)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/media/" + mediaId).header("Authorization", "Bearer " + gamer2))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(PNG));

        mvc.perform(get("/api/eventos/" + id).header("Authorization", "Bearer " + gamer2))
                .andExpect(jsonPath("$.comunidad.media", hasSize(2)));

        mvc.perform(delete("/api/media/" + mediaId).header("Authorization", "Bearer " + gamer2))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/media/" + mediaId).header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isNoContent());
    }

    @Test
    void archivoDisfrazadoEsRechazado() throws Exception {
        String gamer1 = login("gamer1", "Gamer2026");
        Integer id = crearEvento(gamer1);
        // Un HTML con extension y Content-Type de imagen
        byte[] html = "<html><script>alert(1)</script></html>".getBytes();
        mvc.perform(multipart("/api/eventos/" + id + "/media")
                        .file(new MockMultipartFile("archivo", "foto.png", "image/png", html))
                        .header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isUnsupportedMediaType());

        byte[] grande = new byte[com.duoc.gamerzone.api.service.MediaService.MAX_FOTO + 1];
        System.arraycopy(PNG, 0, grande, 0, PNG.length);
        mvc.perform(multipart("/api/eventos/" + id + "/media")
                        .file(new MockMultipartFile("archivo", "grande.png", "image/png", grande))
                        .header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isPayloadTooLarge());
    }

    @Test
    void comentarValorarYCompartir() throws Exception {
        String gamer1 = login("gamer1", "Gamer2026");
        String gamer2 = login("gamer2", "Gamer2026");
        Integer id = crearEvento(gamer1);

        String c = mvc.perform(post("/api/eventos/" + id + "/comentarios").header("Authorization", "Bearer " + gamer2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"<b>Buen evento</b>\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autor").value("gamer2"))
                .andReturn().getResponse().getContentAsString();
        Integer comentarioId = JsonPath.read(c, "$.id");
        mvc.perform(post("/api/eventos/" + id + "/comentarios").header("Authorization", "Bearer " + gamer2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"  \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/comentarios/" + comentarioId).header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/eventos/" + id + "/valoracion").header("Authorization", "Bearer " + gamer1)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estrellas\":5}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/eventos/" + id + "/valoracion").header("Authorization", "Bearer " + gamer2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estrellas\":2}"))
                .andExpect(jsonPath("$.promedio").value(3.5));
        // Volver a valorar actualiza, no suma otra valoracion
        mvc.perform(put("/api/eventos/" + id + "/valoracion").header("Authorization", "Bearer " + gamer2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estrellas\":3}"))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.promedio").value(4.0));
        mvc.perform(put("/api/eventos/" + id + "/valoracion").header("Authorization", "Bearer " + gamer2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estrellas\":9}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/eventos/" + id + "/compartir").header("Authorization", "Bearer " + gamer2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"mensaje\":\"Vamos todos\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/compartidos/recientes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/compartidos/recientes").header("Authorization", "Bearer " + gamer1))
                .andExpect(jsonPath("$[0].usuario").value("gamer2"))
                .andExpect(jsonPath("$[0].mensaje").value("Vamos todos"));
        mvc.perform(get("/api/perfil/compartidos").header("Authorization", "Bearer " + gamer2))
                .andExpect(jsonPath("$[0].eventoId").value(id));

        mvc.perform(get("/api/eventos/" + id).header("Authorization", "Bearer " + gamer2))
                .andExpect(jsonPath("$.comunidad.comentarios", hasSize(1)))
                .andExpect(jsonPath("$.comunidad.miValoracion").value(3))
                .andExpect(jsonPath("$.comunidad.vecesCompartido").value(1));

        // Al eliminar el evento se borran sus comentarios, valoraciones y compartidos
        mvc.perform(delete("/api/eventos/" + id).header("Authorization", "Bearer " + gamer1))
                .andExpect(status().isNoContent());
    }

    @Test
    void eventoConFotoNoPermitidaEsRechazado() throws Exception {
        String admin = login("admin", "Admin2026");
        String evento = """
                {"nombre":"X","descripcion":"X","videojuego":"X","categoria":"X","modalidad":"ONLINE",
                 "pais":"Chile","ciudad":"Santiago","fechaHora":"2030-01-01T10:00:00","organizador":"X",
                 "requisitos":"X","inscripcion":"X","fotos":["javascript:alert(1)"]}
                """;
        mvc.perform(post("/api/eventos").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content(evento))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registroCreaUsuarioConRolUser() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"username\":\"ana_test\",\"email\":\"ana@test.cl\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"username\":\"ana_test\",\"email\":\"otra@test.cl\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"username\":\"ab\",\"email\":\"malo\",\"password\":\"corta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.username").exists());

        String token = login("ana_test", "Clave2026");
        mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("USER"));
    }

    @Test
    void perfilSeActualizaYFiltraValoresNoPermitidos() throws Exception {
        String token = login("gamer2", "Gamer2026");
        mvc.perform(put("/api/perfil").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreJugador\":\"DiegoPro\",\"avatar\":\"../../etc/passwd\",\"juegos\":[\"Valorant\",\"JuegoFalso\"],\"notificarEmail\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreJugador").value("DiegoPro"))
                .andExpect(jsonPath("$.avatar").value("avatar-1.svg"))
                .andExpect(jsonPath("$.juegos", hasSize(1)));
    }

    @Test
    void loginSeBloqueaDespuesDeCincoFallos() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Bloqueo\",\"username\":\"bloq_test\",\"email\":\"bloq@test.cl\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isCreated());

        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"bloq_test\",\"password\":\"mala" + i + "\"}"))
                    .andExpect(status().isUnauthorized());
        }
        // Bloqueado aunque ahora la clave sea correcta
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"BLOQ_TEST\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void respuestasIncluyenCabecerasDeSeguridad() throws Exception {
        mvc.perform(get("/api/banners"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"))
                .andExpect(header().string("Cross-Origin-Resource-Policy", "same-origin"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().exists("Permissions-Policy"));
    }

    @Test
    void eventoConFotoExternaEsRechazado() throws Exception {
        String admin = login("admin", "Admin2026");
        String evento = """
                {"nombre":"X","descripcion":"X","videojuego":"X","categoria":"X","modalidad":"ONLINE",
                 "pais":"Chile","ciudad":"Santiago","fechaHora":"2030-01-01T10:00:00","organizador":"X",
                 "requisitos":"X","inscripcion":"X","fotos":["https://otro-sitio.com/foto.jpg"]}
                """;
        mvc.perform(post("/api/eventos").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content(evento))
                .andExpect(status().isBadRequest());
    }

    private String loginCompleto(String user, String pass) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private org.springframework.test.web.servlet.ResultActions renovar(String refresh) throws Exception {
        return mvc.perform(post("/api/auth/renovar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refresh + "\"}"));
    }

    @Test
    void elRefreshTokenRotaYAlReutilizarloSeCierranLasSesiones() throws Exception {
        String login = loginCompleto("gamer2", "Gamer2026");
        String refresh1 = JsonPath.read(login, "$.refreshToken");
        String otraSesion = JsonPath.read(loginCompleto("gamer2", "Gamer2026"), "$.refreshToken");

        String renovado = renovar(refresh1).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.rol").value("USER"))
                .andReturn().getResponse().getContentAsString();
        String refresh2 = JsonPath.read(renovado, "$.refreshToken");
        mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + JsonPath.read(renovado, "$.token")))
                .andExpect(status().isOk());

        // Alguien usa el refresh token viejo: se detecta y se cierran todas las sesiones del usuario
        renovar(refresh1).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("uso indebido")));
        renovar(refresh2).andExpect(status().isUnauthorized());
        renovar(otraSesion).andExpect(status().isUnauthorized());
    }

    @Test
    void cerrarSesionAnulaElRefreshToken() throws Exception {
        String refresh = JsonPath.read(loginCompleto("gamer1", "Gamer2026"), "$.refreshToken");
        mvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isNoContent());
        renovar(refresh).andExpect(status().isUnauthorized());
        renovar("token-inventado").andExpect(status().isUnauthorized());
    }

    @Test
    void empresaGestionaSusMarcasYLosDemasNo() throws Exception {
        String empresa = login("hyperbyte", "Empresa2026");
        String gamer = login("gamer1", "Gamer2026");
        String marca = "{\"marca\":\"VoltPad\",\"slogan\":\"Controles inalámbricos\",\"color\":\"#e11d48\","
                + "\"secciones\":[\"COMUNIDAD\",\"EVENTO\"],\"eventos\":[2]}";

        mvc.perform(post("/api/empresa/marcas").header("Authorization", "Bearer " + gamer)
                        .contentType(MediaType.APPLICATION_JSON).content(marca))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/empresa/marcas")).andExpect(status().isUnauthorized());

        String creada = mvc.perform(post("/api/empresa/marcas").header("Authorization", "Bearer " + empresa)
                        .contentType(MediaType.APPLICATION_JSON).content(marca))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.empresa").value("HyperByte SpA"))
                .andExpect(jsonPath("$.eventos[0].id").value(2))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(creada, "$.id");

        mvc.perform(get("/api/banners").param("seccion", "COMUNIDAD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].marca", org.hamcrest.Matchers.hasItem("VoltPad")));
        mvc.perform(get("/api/banners/evento/2").header("Authorization", "Bearer " + gamer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].marca", org.hamcrest.Matchers.hasItem("VoltPad")));
        mvc.perform(get("/api/banners/evento/2")).andExpect(status().isUnauthorized());

        mvc.perform(put("/api/empresa/marcas/" + id + "/activo").header("Authorization", "Bearer " + empresa)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
        mvc.perform(get("/api/banners").param("seccion", "COMUNIDAD"))
                .andExpect(jsonPath("$[*].marca", org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("VoltPad"))));

        // PixelFuel no es de esta empresa
        mvc.perform(put("/api/empresa/marcas/3/activo").header("Authorization", "Bearer " + empresa)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/banners").param("seccion", "OTRA")).andExpect(status().isBadRequest());
    }

    @Test
    void soloElAdminVeYDesactivaTodasLasMarcas() throws Exception {
        String admin = login("admin", "Admin2026");
        mvc.perform(get("/api/admin/marcas").header("Authorization", "Bearer " + login("hyperbyte", "Empresa2026")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/marcas").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].marca").value("HyperByte"));
        mvc.perform(put("/api/admin/marcas/4/activo").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/admin/marcas/4/activo").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":true}"))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void registroDeEmpresaEntraConRolEmpresa() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Tomás\",\"username\":\"voltpad\",\"email\":\"t@voltpad.cl\","
                                + "\"password\":\"Clave2026\",\"tipo\":\"EMPRESA\",\"empresa\":\"VoltPad Ltda\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Eva\",\"username\":\"eva_admin\",\"email\":\"e@t.cl\","
                                + "\"password\":\"Clave2026\",\"tipo\":\"ADMIN\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + login("voltpad", "Clave2026")))
                .andExpect(jsonPath("$.rol").value("EMPRESA"));
    }
}
