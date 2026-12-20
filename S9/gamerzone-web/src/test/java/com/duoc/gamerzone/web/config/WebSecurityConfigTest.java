package com.duoc.gamerzone.web.config;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.dto.BannerDto;
import com.duoc.gamerzone.web.api.dto.ComentarioDto;
import com.duoc.gamerzone.web.api.dto.ComentarioModeracionDto;
import com.duoc.gamerzone.web.api.dto.Comunidad;
import com.duoc.gamerzone.web.api.dto.EventoDetalle;
import com.duoc.gamerzone.web.api.dto.MarcaDto;
import com.duoc.gamerzone.web.api.dto.UsuarioAdminDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WebSecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ApiClient apiClient;

    @Test
    void cadaFalloDeLoginTieneSuMensaje() {
        assertThat(WebSecurityConfig.motivo(new AuthenticationServiceException("x"))).isEqualTo("api");
        assertThat(WebSecurityConfig.motivo(new LockedException("x"))).isEqualTo("bloqueado");
        assertThat(WebSecurityConfig.motivo(new DisabledException("x"))).isEqualTo("desactivada");
        assertThat(WebSecurityConfig.motivo(new BadCredentialsException("x"))).isEqualTo("error");
    }

    @Test
    void laAdministracionPideLogin() throws Exception {
        mvc.perform(get("/admin/usuarios")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/comentarios")).andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void unUsuarioNormalNoEntraALaAdministracion() throws Exception {
        mvc.perform(get("/admin/usuarios")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/comentarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void elAdminEntraALaAdministracion() throws Exception {
        mvc.perform(get("/admin/usuarios")).andExpect(status().isOk());
        mvc.perform(get("/admin/comentarios")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void lasVistasDeAdministracionMuestranLosDatos() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 18, 30);
        when(apiClient.usuarios()).thenReturn(List.of(
                new UsuarioAdminDto(1L, "admin", "Admin", "admin@test.cl", "ADMIN", true, fecha),
                new UsuarioAdminDto(2L, "gamer1", "Camila", "gamer1@test.cl", "USER", false, fecha)));
        when(apiClient.comentariosModeracion("PENDIENTE")).thenReturn(List.of(new ComentarioModeracionDto(5L, 2L,
                "Copa", "gamer1", "Vendo cuentas robadas", "PENDIENTE", "Puede contener contenido ilegal", fecha, null)));

        mvc.perform(get("/admin/usuarios"))
                .andExpect(content().string(containsString("Hacer admin")))
                .andExpect(content().string(containsString("Desactivada")))
                .andExpect(content().string(containsString("Tu cuenta")));
        mvc.perform(get("/admin/comentarios"))
                .andExpect(content().string(containsString("Motivo: Puede contener contenido ilegal")))
                .andExpect(content().string(containsString("01/12/2026 18:30")));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void elAutorVeSuComentarioEnRevision() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2030, 1, 1, 10, 0);
        Comunidad comunidad = new Comunidad(List.of(), List.of(
                new ComentarioDto(1L, "gamer2", "Nos vemos ahi", fecha, "PUBLICADO", null),
                new ComentarioDto(2L, "gamer1", "Eres un idiota", fecha, "PENDIENTE", "Puede contener lenguaje ofensivo")),
                4.5, 2, null, 0);
        when(apiClient.detalle(1L)).thenReturn(new EventoDetalle(1L, "Copa", "d", "Valorant", "Torneo", "ONLINE",
                "Chile", "Santiago", null, "https://example.com", fecha, "Liga", "r", "i", 10, false, false, false,
                null, List.of(), List.of(), 3, "gamer2", comunidad));

        mvc.perform(get("/evento/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("En revisión")))
                .andExpect(content().string(not(containsString("No publicado"))));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void soloLasEmpresasEntranAMisMarcas() throws Exception {
        mvc.perform(get("/empresa/marcas")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/marcas")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "hyperbyte", roles = "EMPRESA")
    void laEmpresaVeSusMarcasYElFormulario() throws Exception {
        when(apiClient.misMarcas()).thenReturn(List.of(new MarcaDto(1L, "HyperByte", "Periféricos", "#7c3aed", true,
                "HyperByte SpA", List.of("INICIO", "EVENTO"), List.of(new MarcaDto.EventoRef(1L, "Copa Andina")))));
        mvc.perform(get("/empresa/marcas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("INICIO, EVENTO")))
                .andExpect(content().string(containsString("Copa Andina")))
                .andExpect(content().string(containsString("Mis marcas")));
        mvc.perform(get("/empresa/marcas/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Editar marca")))
                .andExpect(content().string(containsString("Detalle de evento")));
        mvc.perform(get("/empresa/marcas/nueva")).andExpect(content().string(containsString("Nueva marca")));
        mvc.perform(get("/admin/marcas")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void elAdminVeLasMarcasDeTodasLasEmpresas() throws Exception {
        when(apiClient.todasLasMarcas()).thenReturn(List.of(new MarcaDto(4L, "FibraMax", "Internet", "#f97316", false,
                "GamerZone", List.of("INICIO"), List.of())));
        mvc.perform(get("/admin/marcas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FibraMax")))
                .andExpect(content().string(containsString("Desactivada")));
    }

    @Test
    void elInicioMuestraLaPublicidadDeSuSeccion() throws Exception {
        when(apiClient.banners("INICIO")).thenReturn(List.of(new BannerDto("PixelFuel", "Bebida", "#22c55e", null)));
        mvc.perform(get("/home")).andExpect(content().string(containsString("PixelFuel")));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void elEventoMuestraLasMarcasPresentes() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2030, 1, 1, 10, 0);
        when(apiClient.detalle(1L)).thenReturn(new EventoDetalle(1L, "Copa", "d", "Valorant", "Torneo", "ONLINE",
                "Chile", "Santiago", null, "https://example.com", fecha, "Liga", "r", "i", 10, false, false, false,
                null, List.of(), List.of(), 3, "gamer2", new Comunidad(List.of(), List.of(), 0, 0, null, 0)));
        when(apiClient.bannersEvento(1L)).thenReturn(List.of(new BannerDto("HyperByte", "s", "#7c3aed", "HyperByte SpA")));
        when(apiClient.banners("COMUNIDAD")).thenReturn(List.of(new BannerDto("PixelFuel", "s", "#22c55e", null)));
        mvc.perform(get("/evento/1"))
                .andExpect(content().string(containsString("Marcas presentes en este evento")))
                .andExpect(content().string(containsString("HyperByte SpA")))
                .andExpect(content().string(containsString("Marcas de la comunidad")));
    }

    @Test
    @WithMockUser(username = "gamer1", roles = "USER")
    void cerrarSesionAvisaALaApi() throws Exception {
        mvc.perform(post("/logout").with(csrf())).andExpect(redirectedUrl("/login?logout"));
        verify(apiClient).cerrarSesion(any());
    }

    @Test
    void elRegistroOfreceCuentaDeEmpresa() throws Exception {
        mvc.perform(get("/registro"))
                .andExpect(content().string(containsString("Empresa (publicidad de marcas)")))
                .andExpect(content().string(containsString("data-solo-empresa")));
    }
}

