package com.duoc.gamerzone.api;

import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Modalidad;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// Datos de prueba reutilizables para las pruebas unitarias
public final class Datos {

    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    private Datos() {
    }

    public static Usuario usuario(String username, Rol rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setNombre("Nombre " + username);
        u.setEmail(username + "@test.cl");
        u.setPasswordHash("$2a$10$hash");
        u.setRol(rol);
        u.setNombreJugador(username);
        return u;
    }

    public static Evento evento(Usuario autor) {
        Evento e = new Evento();
        e.setNombre("Copa de prueba");
        e.setDescripcion("Descripcion");
        e.setVideojuego("Valorant");
        e.setCategoria("Torneo");
        e.setModalidad(Modalidad.PRESENCIAL);
        e.setPais("Chile");
        e.setCiudad("Santiago");
        e.setDireccion("Av. Siempre Viva 123");
        e.setFechaHora(LocalDateTime.of(2030, 1, 1, 10, 0));
        e.setOrganizador("Liga");
        e.setRequisitos("Ninguno");
        e.setInscripcion("Gratis");
        e.setFotos(new ArrayList<>(List.of("copa-lol-1.svg")));
        e.setAutor(autor);
        return e;
    }

    public static <T> T conId(T entidad, long id) {
        ReflectionTestUtils.setField(entidad, "id", id);
        return entidad;
    }

    public static <T> Set<ConstraintViolation<T>> validar(T objeto) {
        return VALIDADOR.validate(objeto);
    }
}
