package com.duoc.gamerzone.web.api;

import com.duoc.gamerzone.web.api.dto.BannerDto;
import com.duoc.gamerzone.web.api.dto.ComentarioDto;
import com.duoc.gamerzone.web.api.dto.ComentarioModeracionDto;
import com.duoc.gamerzone.web.api.dto.CompartidoDto;
import com.duoc.gamerzone.web.api.dto.ErrorApi;
import com.duoc.gamerzone.web.api.dto.EventoDetalle;
import com.duoc.gamerzone.web.api.dto.EventoResumen;
import com.duoc.gamerzone.web.api.dto.FiltrosDto;
import com.duoc.gamerzone.web.api.dto.LoginResponse;
import com.duoc.gamerzone.web.api.dto.MarcaDto;
import com.duoc.gamerzone.web.api.dto.PerfilDto;
import com.duoc.gamerzone.web.api.dto.UsuarioAdminDto;
import com.duoc.gamerzone.web.security.TokenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

// Cliente REST para consumir gamerzone-api
@Component
public class ApiClient {

    private static final ParameterizedTypeReference<List<EventoResumen>> LISTA_EVENTOS = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<BannerDto>> LISTA_BANNERS = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<MarcaDto>> LISTA_MARCAS = new ParameterizedTypeReference<>() {};

    private final RestClient rest;

    public ApiClient(@Value("${api.url}") String apiUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.rest = RestClient.builder().baseUrl(apiUrl).requestFactory(factory).build();
    }

    // Devuelve vacio si las credenciales no son validas
    public Optional<LoginResponse> login(String username, String password) {
        try {
            return Optional.ofNullable(rest.post().uri("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("username", username, "password", password))
                    .retrieve()
                    .body(LoginResponse.class));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 401 || e.getStatusCode().value() == 400) {
                return Optional.empty();
            }
            throw convertir(e);
        } catch (ResourceAccessException e) {
            throw new ApiNoDisponibleException(e);
        }
    }

    // Pide un JWT nuevo; la API rota el refresh token en cada llamada
    public LoginResponse renovar(String refreshToken) {
        try {
            LoginResponse r = rest.post().uri("/auth/renovar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("refreshToken", refreshToken))
                    .retrieve()
                    .body(LoginResponse.class);
            if (r == null) {
                throw new SesionExpiradaException();
            }
            return r;
        } catch (RestClientResponseException e) {
            throw new SesionExpiradaException();
        } catch (ResourceAccessException e) {
            throw new ApiNoDisponibleException(e);
        }
    }

    // Al cerrar sesion en el sitio tambien se anula el refresh token en la API
    public void cerrarSesion(Authentication auth) {
        if (auth == null || !(auth.getDetails() instanceof TokenApi token)) {
            return;
        }
        try {
            rest.post().uri("/auth/logout")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("refreshToken", token.refresh()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException | ResourceAccessException e) {
            // La sesion del sitio se cierra igual; el refresh token vence solo
        }
    }

    public void registrar(Map<String, String> datos) {
        llamar(() -> rest.post().uri("/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve()
                .toBodilessEntity());
    }

    public List<EventoResumen> recientes(int limite) {
        return llamar(() -> rest.get().uri("/eventos/recientes?limite={l}", limite).retrieve().body(LISTA_EVENTOS));
    }

    public List<EventoResumen> populares(int limite) {
        return llamar(() -> rest.get().uri("/eventos/populares?limite={l}", limite).retrieve().body(LISTA_EVENTOS));
    }

    // Publicidad activa en una seccion del sitio (INICIO, BUSQUEDA, EVENTO o COMUNIDAD)
    public List<BannerDto> banners(String seccion) {
        return llamar(() -> rest.get().uri("/banners?seccion={s}", seccion).retrieve().body(LISTA_BANNERS));
    }

    // Marcas que estaran presentes en un evento
    public List<BannerDto> bannersEvento(long eventoId) {
        return llamar(() -> rest.get().uri("/banners/evento/{id}", eventoId)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(LISTA_BANNERS));
    }

    public List<MarcaDto> misMarcas() {
        return llamar(() -> rest.get().uri("/empresa/marcas")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(LISTA_MARCAS));
    }

    public MarcaDto crearMarca(Map<String, Object> datos) {
        return llamar(() -> rest.post().uri("/empresa/marcas")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve().body(MarcaDto.class));
    }

    public MarcaDto actualizarMarca(long id, Map<String, Object> datos) {
        return llamar(() -> rest.put().uri("/empresa/marcas/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve().body(MarcaDto.class));
    }

    public void activarMarca(long id, boolean activo) {
        enviarJson("/empresa/marcas/{id}/activo", id, Map.of("activo", activo), true);
    }

    public List<MarcaDto> todasLasMarcas() {
        return llamar(() -> rest.get().uri("/admin/marcas")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(LISTA_MARCAS));
    }

    public void activarMarcaAdmin(long id, boolean activo) {
        enviarJson("/admin/marcas/{id}/activo", id, Map.of("activo", activo), true);
    }

    public FiltrosDto filtros() {
        return llamar(() -> rest.get().uri("/eventos/filtros").retrieve().body(FiltrosDto.class));
    }

    // Solo se mandan los filtros que tienen valor
    public List<EventoResumen> buscar(Map<String, String> filtros) {
        return llamar(() -> rest.get().uri(b -> {
            b.path("/eventos/buscar");
            filtros.forEach((k, v) -> {
                if (v != null && !v.isBlank()) b.queryParam(k, v);
            });
            return b.build();
        }).retrieve().body(LISTA_EVENTOS));
    }

    public EventoDetalle detalle(long id) {
        return llamar(() -> rest.get().uri("/eventos/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(EventoDetalle.class));
    }

    public PerfilDto perfil() {
        return llamar(() -> rest.get().uri("/perfil")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(PerfilDto.class));
    }

    public Map<String, List<String>> opcionesPerfil() {
        return llamar(() -> rest.get().uri("/perfil/opciones")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(new ParameterizedTypeReference<Map<String, List<String>>>() {}));
    }

    public PerfilDto actualizarPerfil(Map<String, Object> datos) {
        return llamar(() -> rest.put().uri("/perfil")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve().body(PerfilDto.class));
    }

    public EventoDetalle crearEvento(Map<String, Object> datos) {
        return llamar(() -> rest.post().uri("/eventos")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve().body(EventoDetalle.class));
    }

    public void eliminarEvento(long id) {
        llamar(() -> rest.delete().uri("/eventos/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().toBodilessEntity());
    }

    public void subirMedia(long eventoId, byte[] datos) {
        MultiValueMap<String, Object> partes = new LinkedMultiValueMap<>();
        // El nombre original no se reenvia, la API detecta el tipo por el contenido
        partes.add("archivo", new ByteArrayResource(datos) {
            @Override
            public String getFilename() {
                return "archivo";
            }
        });
        llamar(() -> rest.post().uri("/eventos/{id}/media", eventoId)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(partes)
                .retrieve().toBodilessEntity());
    }

    public ResponseEntity<byte[]> media(long id) {
        return llamar(() -> rest.get().uri("/media/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().toEntity(byte[].class));
    }

    public void eliminarMedia(long id) {
        llamar(() -> rest.delete().uri("/media/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().toBodilessEntity());
    }

    // Devuelve el comentario con su estado: Puede quedar en revision por la moderacion
    public ComentarioDto comentar(long eventoId, String texto) {
        return llamar(() -> rest.post().uri("/eventos/{id}/comentarios", eventoId)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("texto", texto == null ? "" : texto))
                .retrieve().body(ComentarioDto.class));
    }

    public List<UsuarioAdminDto> usuarios() {
        return llamar(() -> rest.get().uri("/admin/usuarios")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(new ParameterizedTypeReference<List<UsuarioAdminDto>>() {}));
    }

    public void cambiarRol(long id, String rol) {
        enviarJson("/admin/usuarios/{id}/rol", id, Map.of("rol", rol == null ? "" : rol), true);
    }

    public void cambiarActivo(long id, boolean activo) {
        enviarJson("/admin/usuarios/{id}/activo", id, Map.of("activo", activo), true);
    }

    public List<ComentarioModeracionDto> comentariosModeracion(String estado) {
        return llamar(() -> rest.get().uri("/admin/comentarios?estado={e}", estado)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(new ParameterizedTypeReference<List<ComentarioModeracionDto>>() {}));
    }

    public void moderarComentario(long id, String estado) {
        enviarJson("/admin/comentarios/{id}/estado", id, Map.of("estado", estado), true);
    }

    public void eliminarComentario(long id) {
        llamar(() -> rest.delete().uri("/comentarios/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().toBodilessEntity());
    }

    public void valorar(long eventoId, Integer estrellas) {
        Map<String, Object> body = new HashMap<>();
        body.put("estrellas", estrellas);
        enviarJson("/eventos/{id}/valoracion", eventoId, body, true);
    }

    public void compartir(long eventoId, String mensaje) {
        enviarJson("/eventos/{id}/compartir", eventoId, Map.of("mensaje", mensaje == null ? "" : mensaje), false);
    }

    public List<CompartidoDto> compartidosRecientes(int limite) {
        return llamar(() -> rest.get().uri("/compartidos/recientes?limite={l}", limite)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(new ParameterizedTypeReference<List<CompartidoDto>>() {}));
    }

    public List<CompartidoDto> misCompartidos() {
        return llamar(() -> rest.get().uri("/perfil/compartidos")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve().body(new ParameterizedTypeReference<List<CompartidoDto>>() {}));
    }

    private void enviarJson(String uri, long id, Map<String, ?> body, boolean put) {
        llamar(() -> (put ? rest.put() : rest.post()).uri(uri, id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve().toBodilessEntity());
    }

    private String bearer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof TokenApi token) {
            return "Bearer " + token.vigente(Instant.now(), this::renovar);
        }
        throw new SesionExpiradaException();
    }

    private <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 401) {
                throw new SesionExpiradaException();
            }
            throw convertir(e);
        } catch (ResourceAccessException e) {
            throw new ApiNoDisponibleException(e);
        }
    }

    private ApiException convertir(RestClientResponseException e) {
        ErrorApi error = null;
        try {
            error = e.getResponseBodyAs(ErrorApi.class);
        } catch (RuntimeException ignored) {
            // La respuesta no venia en JSON
        }
        int status = e.getStatusCode().value();
        return error == null
                ? new ApiException(status, "Error al comunicarse con la API", Map.of())
                : new ApiException(status, error.mensaje(), error.errores());
    }
}
