package com.duoc.gamerzone.api.config;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Rutas publicas, privadas y de administrador, y las funcionalidades de S6 y S7 de punta a punta
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder encoder;

    private String login(String user, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    void lasClavesSeGuardanConBcrypt() {
        String hash = encoder.encode("Gamer2026");
        assertThat(hash).startsWith("$2a$").isNotEqualTo("Gamer2026");
        assertThat(encoder.matches("Gamer2026", hash)).isTrue();
    }

    @Test
    void laAdministracionEsSoloParaAdmin() throws Exception {
        mvc.perform(get("/api/admin/usuarios")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + login("gamer1", "Gamer2026")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("No tienes permisos para esta acción"));
        mvc.perform(get("/api/admin/comentarios").header("Authorization", "Bearer " + login("admin", "Admin2026")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + login("admin", "Admin2026")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void unaCuentaDesactivadaNoEntraYSuTokenDejaDeServir() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Temporal\",\"username\":\"temporal_s8\",\"email\":\"temp@s8.cl\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isCreated());
        String tokenUsuario = login("temporal_s8", "Clave2026");
        String admin = login("admin", "Admin2026");
        String lista = mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + admin))
                .andReturn().getResponse().getContentAsString();
        java.util.List<Integer> ids = JsonPath.read(lista, "$[?(@.username == 'temporal_s8')].id");
        Integer id = ids.get(0);

        mvc.perform(put("/api/admin/usuarios/" + id + "/activo").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"temporal_s8\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("Tu cuenta está desactivada. Contacta a un administrador"));
        mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + tokenUsuario)).andExpect(status().isUnauthorized());
    }

    @Test
    void unComentarioOfensivoQuedaEnRevisionHastaQueElAdminLoPublique() throws Exception {
        String gamer1 = login("gamer1", "Gamer2026");
        String gamer2 = login("gamer2", "Gamer2026");
        String admin = login("admin", "Admin2026");
        String c = mvc.perform(post("/api/eventos/2/comentarios").header("Authorization", "Bearer " + gamer1)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"El organizador es un idiota\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(c, "$.id");

        mvc.perform(get("/api/eventos/2").header("Authorization", "Bearer " + gamer2))
                .andExpect(jsonPath("$.comunidad.comentarios[?(@.id == " + id + ")]").isEmpty());
        mvc.perform(get("/api/eventos/2").header("Authorization", "Bearer " + gamer1))
                .andExpect(jsonPath("$.comunidad.comentarios[*].id", hasItem(id)));

        mvc.perform(put("/api/admin/comentarios/" + id + "/estado").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"PUBLICADO\"}"))
                .andExpect(jsonPath("$.moderadoPor").value("admin"));
        mvc.perform(get("/api/eventos/2").header("Authorization", "Bearer " + gamer2))
                .andExpect(jsonPath("$.comunidad.comentarios[*].id", hasItem(id)));
    }
}
