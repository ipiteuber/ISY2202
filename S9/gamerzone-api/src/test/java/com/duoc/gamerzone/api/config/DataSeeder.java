package com.duoc.gamerzone.api.config;

import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.CategoriaPalabra;
import com.duoc.gamerzone.api.model.PalabraBloqueada;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Modalidad;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.BannerRepository;
import com.duoc.gamerzone.api.repository.EventoRepository;
import com.duoc.gamerzone.api.repository.PalabraBloqueadaRepository;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// Datos de prueba para los tests, en la VM los carga crear_bd.sql
@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EventoRepository eventoRepository;
    private final BannerRepository bannerRepository;
    private final PasswordEncoder passwordEncoder;
    private final PalabraBloqueadaRepository palabraRepository;

    public DataSeeder(UsuarioRepository usuarioRepository, EventoRepository eventoRepository,
                      BannerRepository bannerRepository, PasswordEncoder passwordEncoder,
                      PalabraBloqueadaRepository palabraRepository) {
        this.palabraRepository = palabraRepository;
        this.usuarioRepository = usuarioRepository;
        this.eventoRepository = eventoRepository;
        this.bannerRepository = bannerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            crearUsuario("admin", "Administrador GamerZone", "admin@gamerzone.test", "Admin2026", Rol.ADMIN);
            crearUsuario("gamer1", "Camila Rojas", "gamer1@gamerzone.test", "Gamer2026", Rol.USER);
            crearUsuario("gamer2", "Diego Muñoz", "gamer2@gamerzone.test", "Gamer2026", Rol.USER);
            crearUsuario("hyperbyte", "Paula Soto", "marketing@hyperbyte.test", "Empresa2026", Rol.EMPRESA)
                    .setEmpresa("HyperByte SpA");
        }
        if (eventoRepository.count() == 0) {
            cargarEventos();
        }
        if (bannerRepository.count() == 0) {
            cargarMarcas();
        }
        if (palabraRepository.count() == 0) {
            palabraRepository.saveAll(List.of(
                    new PalabraBloqueada("idiota", CategoriaPalabra.OFENSIVO),
                    new PalabraBloqueada("puta", CategoriaPalabra.OFENSIVO),
                    new PalabraBloqueada("imbécil", CategoriaPalabra.OFENSIVO),
                    new PalabraBloqueada("cuentas robadas", CategoriaPalabra.ILEGAL)));
        }
    }

    // HyperByte y NovaSeat son de la empresa de prueba; las otras dos no tienen empresa
    private void cargarMarcas() {
        Usuario empresa = usuarioRepository.findByUsername("hyperbyte").orElseThrow();
        Evento copa = eventoRepository.findById(1L).orElseThrow();
        Banner hyper = marca("HyperByte", "Periféricos que siguen tu ritmo", "#7c3aed",
                Set.of(Seccion.INICIO, Seccion.EVENTO), empresa);
        hyper.setEventos(Set.of(copa));
        bannerRepository.saveAll(List.of(hyper,
                marca("NovaSeat", "Sillas gamer para maratones largas", "#0ea5e9",
                        Set.of(Seccion.INICIO, Seccion.BUSQUEDA), empresa),
                marca("PixelFuel", "Bebida energética sin azúcar", "#22c55e",
                        Set.of(Seccion.INICIO, Seccion.COMUNIDAD), null),
                marca("FibraMax", "Internet de baja latencia", "#f97316", Set.of(Seccion.INICIO), null)));
    }

    private static Banner marca(String nombre, String slogan, String color, Set<Seccion> secciones, Usuario empresa) {
        Banner b = new Banner(nombre, slogan, color);
        b.setSecciones(secciones);
        b.setEmpresa(empresa);
        return b;
    }

    private Usuario crearUsuario(String username, String nombre, String email, String clave, Rol rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(clave));
        u.setRol(rol);
        u.setNombreJugador(username);
        return usuarioRepository.save(u);
    }

    private void cargarEventos() {
        LocalDateTime hoy = LocalDateTime.now();

        eventoRepository.save(evento("Copa Andina de Valorant", "Valorant", "Torneo", Modalidad.PRESENCIAL,
                "Chile", "Santiago", "Av. Matta 1250, Santiago Centro", null,
                LocalDateTime.of(2026, 11, 14, 10, 0), "Liga Gamer Chile",
                "Torneo 5v5 abierto para equipos amateur. Fase de grupos el sábado y playoffs el domingo con transmisión en vivo.",
                "Equipos de 5 jugadores mayores de 16 años. Cuenta de Valorant nivel 20 o superior.",
                "Inscripción por equipo en la mesa de acreditación o con el formulario del organizador. Valor $10.000 por equipo.",
                32, true, true, false, "Metro Línea 2, estación Franklin",
                List.of("Coach Rayo (ex jugador pro)", "Equipo Cóndores eSports"), "copa-valorant", true, 120, hoy.minusDays(9)));

        eventoRepository.save(evento("GameFest Valparaíso", "Multijuego", "Convención", Modalidad.PRESENCIAL,
                "Chile", "Valparaíso", "Av. Errázuriz 1834, Valparaíso", null,
                LocalDateTime.of(2026, 11, 28, 11, 0), "Productora PixelSur",
                "Dos días de stands, preventas, charlas de desarrollo de videojuegos y zona de juegos libres.",
                "Entrada general para todo público. Menores de 14 años deben ir acompañados de un adulto.",
                "Entradas en boletería del recinto o en preventa online. General $8.000, estudiantes $5.000.",
                1500, true, true, true, "Metro Valparaíso, estación Bellavista",
                List.of("Estudio Indie Pudú Games", "Asociación de Desarrolladores de Videojuegos"), "gamefest", true, 95, hoy.minusDays(8)));

        eventoRepository.save(evento("LAN Party Concepción 48h", "Counter-Strike 2", "LAN Party", Modalidad.PRESENCIAL,
                "Chile", "Concepción", "Calle Barros Arana 980, Concepción", null,
                LocalDateTime.of(2026, 12, 5, 18, 0), "Comunidad LAN Biobío",
                "Trae tu PC y juega 48 horas seguidas. Incluye red cableada, zonas de descanso y minitorneos.",
                "Llevar computador propio, audífonos y cable de red. Mayores de 18 años.",
                "Cupos por persona con pago previo de $15.000. Se confirma por correo con un código QR.",
                80, false, true, true, "Biotrén, estación Concepción",
                List.of("Técnicos de redes invitados"), "lan-concepcion", false, 64, hoy.minusDays(7)));

        eventoRepository.save(evento("Noche Retro Arcade", "Street Fighter II", "Retro", Modalidad.PRESENCIAL,
                "Chile", "Santiago", "Av. Providencia 2124, Providencia", null,
                LocalDateTime.of(2026, 12, 12, 19, 30), "Retro Club Santiago",
                "Máquinas arcade y consolas clásicas en modo libre. Concurso de récords en juegos de los 80 y 90.",
                "Abierto a todo público. Los concursos de récords son para mayores de 12 años.",
                "Entrada liberada con inscripción previa para controlar el aforo.",
                150, false, true, false, "Metro Línea 1, estación Los Leones",
                List.of("Coleccionista Don Joystick"), "retro-arcade", false, 41, hoy.minusDays(6)));

        eventoRepository.save(evento("Copa Online LoL Latam Sur", "League of Legends", "Torneo", Modalidad.ONLINE,
                "Chile", "Santiago", null, "https://example.com/gamerzone/copa-lol",
                LocalDateTime.of(2026, 12, 19, 16, 0), "Liga Gamer Chile",
                "Torneo online 5v5 para el servidor LAS. Partidas al mejor de 3 con casters en vivo.",
                "Equipos de 5 titulares y 1 suplente. Cuentas nivel 30 en el servidor LAS. Discord obligatorio.",
                "Inscripción gratuita por equipo. El enlace de las salas se envía 24 horas antes del torneo.",
                64, false, false, false, null,
                List.of("Casters de la Liga Gamer Chile"), "copa-lol", true, 150, hoy.minusDays(5)));

        eventoRepository.save(evento("Cosplay & Games Viña", "Tekken 8", "Cosplay", Modalidad.PRESENCIAL,
                "Chile", "Viña del Mar", "Av. San Martín 199, Viña del Mar", null,
                LocalDateTime.of(2027, 1, 16, 12, 0), "Otaku Fest Producciones",
                "Concurso de cosplay, pasarela temática y torneos casuales de juegos de pelea.",
                "El concurso de cosplay exige traje hecho por el participante. Torneo de Tekken abierto a todos.",
                "Entradas en boletería. Inscripción al concurso de cosplay hasta una semana antes.",
                800, true, true, true, "Metro Valparaíso, estación Viña del Mar",
                List.of("Jurado internacional de cosplay", "Comunidad FGC Chile"), "cosplay-vina", true, 88, hoy.minusDays(4)));

        eventoRepository.save(evento("Torneo Regional de EA FC", "EA Sports FC", "Torneo", Modalidad.PRESENCIAL,
                "Chile", "La Serena", "Av. Francisco de Aguirre 0350, La Serena", null,
                LocalDateTime.of(2027, 2, 6, 15, 0), "Liga Gamer Chile",
                "Eliminación directa 1v1 en consola. Inscripción por orden de llegada, cupos limitados.",
                "Mayores de 14 años. Se juega con los controles del evento, se permite llevar el propio.",
                "Inscripción el mismo día desde las 13:00 hrs. Valor $3.000.",
                64, true, true, false, "Buses urbanos líneas 1 y 4",
                List.of("Caster invitado del norte"), "ea-fc", false, 37, hoy.minusDays(3)));

        eventoRepository.save(evento("Buenos Aires Gaming Week", "Multijuego", "Convención", Modalidad.PRESENCIAL,
                "Argentina", "Buenos Aires", "Av. Sarmiento 2704, Palermo", null,
                LocalDateTime.of(2027, 2, 20, 10, 0), "Gaming Week Producciones",
                "Una semana de lanzamientos, torneos y charlas con estudios de toda Latinoamérica.",
                "Entrada general para todo público.",
                "Entradas por día o abono semanal en la boletería del predio.",
                5000, true, true, true, "Subte Línea D, estación Plaza Italia",
                List.of("Estudios indie de Latinoamérica", "Streamers invitados"), "ba-gaming", false, 73, hoy.minusDays(2)));

        eventoRepository.save(evento("Lima Fortnite Cup", "Fortnite", "Torneo", Modalidad.ONLINE,
                "Perú", "Lima", null, "https://example.com/gamerzone/fortnite-cup",
                LocalDateTime.of(2027, 3, 6, 18, 0), "Comunidad Gamer Lima",
                "Torneo online en dúos con modalidad battle royale y sistema de puntos por partida.",
                "Dúos de jugadores mayores de 13 años con cuenta de Epic Games verificada.",
                "Inscripción gratuita hasta el día anterior. Se envía el código de sala por correo.",
                100, false, false, false, null,
                List.of("Streamers de la comunidad limeña"), "fortnite-cup", false, 29, hoy.minusDays(1)));

        eventoRepository.save(evento("Maratón Speedrun Solidaria", "Minecraft", "Maratón", Modalidad.ONLINE,
                "Chile", "Santiago", null, "https://example.com/gamerzone/speedrun",
                LocalDateTime.of(2027, 3, 13, 12, 0), "Speedrunners Chile",
                "Doce horas de speedruns en vivo para reunir donaciones a una fundación infantil.",
                "Para participar como runner hay que enviar un video previo con tu mejor tiempo.",
                "Espectadores sin inscripción. Runners postulan con formulario hasta el 1 de marzo.",
                null, false, false, false, null,
                List.of("Runners de la comunidad chilena"), "speedrun", false, 18, hoy));
    }

    private Evento evento(String nombre, String videojuego, String categoria, Modalidad modalidad, String pais,
                          String ciudad, String direccion, String enlace, LocalDateTime fecha, String organizador,
                          String descripcion, String requisitos, String inscripcion, Integer cupos,
                          boolean estacionamiento, boolean comida, boolean alojamiento, String locomocion,
                          List<String> expositores, String slugFotos, boolean destacado, int visitas,
                          LocalDateTime publicado) {
        Evento e = new Evento();
        e.setNombre(nombre);
        e.setVideojuego(videojuego);
        e.setCategoria(categoria);
        e.setModalidad(modalidad);
        e.setPais(pais);
        e.setCiudad(ciudad);
        e.setDireccion(direccion);
        e.setEnlaceAcceso(enlace);
        e.setFechaHora(fecha);
        e.setOrganizador(organizador);
        e.setDescripcion(descripcion);
        e.setRequisitos(requisitos);
        e.setInscripcion(inscripcion);
        e.setCupos(cupos);
        e.setEstacionamiento(estacionamiento);
        e.setComida(comida);
        e.setAlojamiento(alojamiento);
        e.setLocomocion(locomocion);
        e.setExpositores(new ArrayList<>(expositores));
        e.setFotos(new ArrayList<>(List.of(slugFotos + "-1.svg", slugFotos + "-2.svg")));
        e.setDestacado(destacado);
        e.setVisitas(visitas);
        e.setPublicadoEn(publicado);
        e.setAutor(usuarioRepository.findByUsername("admin").orElseThrow());
        return e;
    }
}
