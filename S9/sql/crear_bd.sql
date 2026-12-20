-- Base de datos, usuario, tablas y datos de prueba de GamerZone
-- La clave del usuario tiene que ser la misma de DB_PASSWORD en /etc/gamerzone.env
-- Ejecutar en la VM con: sudo mysql < ~/sql/crear_bd.sql

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS gamerzone CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gamerzone;

-- Se borra y se vuelve a crear para que tome la clave nueva si se ejecuta otra vez
DROP USER IF EXISTS 'gamerzone'@'localhost';
CREATE USER 'gamerzone'@'localhost' IDENTIFIED BY 'GamerZone_Duoc2026';

-- La API solo lee y escribe datos, las tablas se crean aqui con root
GRANT SELECT, INSERT, UPDATE, DELETE ON gamerzone.* TO 'gamerzone'@'localhost';
FLUSH PRIVILEGES;

-- Primero las tablas hijas por las llaves foraneas
DROP TABLE IF EXISTS refresh_tokens;
DROP TABLE IF EXISTS banner_eventos;
DROP TABLE IF EXISTS banner_secciones;
DROP TABLE IF EXISTS palabras_bloqueadas;
DROP TABLE IF EXISTS evento_media;
DROP TABLE IF EXISTS comentarios;
DROP TABLE IF EXISTS valoraciones;
DROP TABLE IF EXISTS compartidos;
DROP TABLE IF EXISTS usuario_juegos;
DROP TABLE IF EXISTS evento_fotos;
DROP TABLE IF EXISTS evento_expositores;
DROP TABLE IF EXISTS eventos;
DROP TABLE IF EXISTS banners;
DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    rol ENUM('ADMIN', 'USER', 'EMPRESA') NOT NULL,
    empresa VARCHAR(80),
    nombre_jugador VARCHAR(25),
    avatar VARCHAR(30),
    notificar_email BIT NOT NULL,
    notificar_nuevos_eventos BIT NOT NULL,
    notificar_recordatorios BIT NOT NULL,
    activo BIT NOT NULL DEFAULT 1,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_username UNIQUE (username),
    CONSTRAINT uk_usuarios_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE usuario_juegos (
    usuario_id BIGINT NOT NULL,
    juego VARCHAR(40),
    CONSTRAINT fk_juegos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

CREATE TABLE banners (
    id BIGINT NOT NULL AUTO_INCREMENT,
    marca VARCHAR(40) NOT NULL,
    slogan VARCHAR(120) NOT NULL,
    color VARCHAR(7) NOT NULL,
    activo BIT NOT NULL,
    empresa_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_banners_empresa FOREIGN KEY (empresa_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

CREATE TABLE eventos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(2000) NOT NULL,
    videojuego VARCHAR(60) NOT NULL,
    categoria VARCHAR(30) NOT NULL,
    modalidad ENUM('ONLINE', 'PRESENCIAL') NOT NULL,
    pais VARCHAR(50) NOT NULL,
    ciudad VARCHAR(60) NOT NULL,
    direccion VARCHAR(150),
    enlace_acceso VARCHAR(255),
    fecha_hora DATETIME(6) NOT NULL,
    organizador VARCHAR(100) NOT NULL,
    requisitos VARCHAR(1000) NOT NULL,
    inscripcion VARCHAR(1000) NOT NULL,
    cupos INTEGER,
    estacionamiento BIT NOT NULL,
    comida BIT NOT NULL,
    alojamiento BIT NOT NULL,
    locomocion VARCHAR(120),
    destacado BIT NOT NULL,
    visitas INTEGER NOT NULL,
    publicado_en DATETIME(6) NOT NULL,
    autor_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_eventos_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

CREATE TABLE evento_expositores (
    evento_id BIGINT NOT NULL,
    orden INTEGER NOT NULL,
    expositor VARCHAR(100),
    PRIMARY KEY (evento_id, orden),
    CONSTRAINT fk_expositores_evento FOREIGN KEY (evento_id) REFERENCES eventos (id)
) ENGINE=InnoDB;

-- Fotos y videos subidos por el autor del evento (maximo 2 MB y 20 MB)
CREATE TABLE evento_media (
    id BIGINT NOT NULL AUTO_INCREMENT,
    evento_id BIGINT NOT NULL,
    tipo ENUM('FOTO', 'VIDEO') NOT NULL,
    content_type VARCHAR(30) NOT NULL,
    datos LONGBLOB NOT NULL,
    tamano INTEGER NOT NULL,
    subido_por BIGINT NOT NULL,
    subido_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_media_evento FOREIGN KEY (evento_id) REFERENCES eventos (id),
    CONSTRAINT fk_media_usuario FOREIGN KEY (subido_por) REFERENCES usuarios (id)
) ENGINE=InnoDB;

CREATE TABLE comentarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    evento_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    texto VARCHAR(500) NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    estado ENUM('PUBLICADO', 'PENDIENTE', 'RECHAZADO') NOT NULL DEFAULT 'PUBLICADO',
    motivo VARCHAR(120),
    moderado_por VARCHAR(20),
    moderado_en DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_comentarios_evento FOREIGN KEY (evento_id) REFERENCES eventos (id),
    CONSTRAINT fk_comentarios_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

-- Terminos que dejan un comentario en revision hasta que un ADMIN lo apruebe o rechace
CREATE TABLE palabras_bloqueadas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    termino VARCHAR(60) NOT NULL,
    categoria ENUM('OFENSIVO', 'ILEGAL') NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_palabra UNIQUE (termino)
) ENGINE=InnoDB;

-- Una valoracion por usuario y evento
CREATE TABLE valoraciones (
    id BIGINT NOT NULL AUTO_INCREMENT,
    evento_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    estrellas INTEGER NOT NULL,
    actualizado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_valoracion UNIQUE (evento_id, usuario_id),
    CONSTRAINT ck_estrellas CHECK (estrellas BETWEEN 1 AND 5),
    CONSTRAINT fk_valoraciones_evento FOREIGN KEY (evento_id) REFERENCES eventos (id),
    CONSTRAINT fk_valoraciones_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

CREATE TABLE compartidos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    evento_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    mensaje VARCHAR(140),
    compartido_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_compartido UNIQUE (evento_id, usuario_id),
    CONSTRAINT fk_compartidos_evento FOREIGN KEY (evento_id) REFERENCES eventos (id),
    CONSTRAINT fk_compartidos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

CREATE TABLE evento_fotos (
    evento_id BIGINT NOT NULL,
    orden INTEGER NOT NULL,
    foto VARCHAR(255),
    PRIMARY KEY (evento_id, orden),
    CONSTRAINT fk_fotos_evento FOREIGN KEY (evento_id) REFERENCES eventos (id)
) ENGINE=InnoDB;

-- Secciones del sitio donde aparece cada marca
CREATE TABLE banner_secciones (
    banner_id BIGINT NOT NULL,
    seccion ENUM('INICIO', 'BUSQUEDA', 'EVENTO', 'COMUNIDAD') NOT NULL,
    PRIMARY KEY (banner_id, seccion),
    CONSTRAINT fk_secciones_banner FOREIGN KEY (banner_id) REFERENCES banners (id)
) ENGINE=InnoDB;

-- Eventos donde la marca estara presente
CREATE TABLE banner_eventos (
    banner_id BIGINT NOT NULL,
    evento_id BIGINT NOT NULL,
    PRIMARY KEY (banner_id, evento_id),
    CONSTRAINT fk_bev_banner FOREIGN KEY (banner_id) REFERENCES banners (id),
    CONSTRAINT fk_bev_evento FOREIGN KEY (evento_id) REFERENCES eventos (id)
) ENGINE=InnoDB;

-- Refresh tokens: solo se guarda el hash SHA-256, nunca el token
CREATE TABLE refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    token_hash CHAR(64) NOT NULL,
    familia CHAR(36) NOT NULL,
    expira_en DATETIME(6) NOT NULL,
    revocado BIT NOT NULL DEFAULT 0,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_hash (token_hash),
    KEY idx_refresh_familia (familia),
    CONSTRAINT fk_refresh_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

-- Usuarios de prueba: admin / Admin2026, gamer1 y gamer2 / Gamer2026, hyperbyte / Empresa2026 (claves con BCrypt)
INSERT INTO usuarios (id, username, email, nombre, password_hash, rol, empresa, nombre_jugador, avatar,
                      notificar_email, notificar_nuevos_eventos, notificar_recordatorios, creado_en) VALUES
(1, 'admin', 'admin@gamerzone.test', 'Administrador GamerZone', '$2a$10$uFEdSsMIeoRoHr5I3IaYyOm7taGCySc2/QcHN3FGHSpYb1kEo1Xi.', 'ADMIN', NULL, 'admin', 'avatar-1.svg', 1, 1, 0, NOW()),
(2, 'gamer1', 'gamer1@gamerzone.test', 'Camila Rojas', '$2a$10$fnSsc9Ju3nNCkXeQAOLHMO5K6lPUAiUfWX/xObq7dYTUjlzx28ATq', 'USER', NULL, 'gamer1', 'avatar-1.svg', 1, 1, 0, NOW()),
(3, 'gamer2', 'gamer2@gamerzone.test', 'Diego Muñoz', '$2a$10$fnSsc9Ju3nNCkXeQAOLHMO5K6lPUAiUfWX/xObq7dYTUjlzx28ATq', 'USER', NULL, 'gamer2', 'avatar-1.svg', 1, 1, 0, NOW()),
(4, 'hyperbyte', 'marketing@hyperbyte.test', 'Paula Soto', '$2a$10$5sdQt/8szkaihlLI7bQmNu2HOW4rFp1LEa11gzNSqJrYnTCuCptX2', 'EMPRESA', 'HyperByte SpA', 'hyperbyte', 'avatar-1.svg', 1, 1, 0, NOW());

-- HyperByte y NovaSeat son de la empresa hyperbyte; PixelFuel y FibraMax no tienen cuenta empresa
INSERT INTO banners (id, marca, slogan, color, activo, empresa_id) VALUES
(1, 'HyperByte', 'Periféricos que siguen tu ritmo', '#7c3aed', 1, 4),
(2, 'NovaSeat', 'Sillas gamer para maratones largas', '#0ea5e9', 1, 4),
(3, 'PixelFuel', 'Bebida energética sin azúcar', '#22c55e', 1, NULL),
(4, 'FibraMax', 'Internet de baja latencia', '#f97316', 1, NULL);

INSERT INTO banner_secciones (banner_id, seccion) VALUES
(1, 'INICIO'), (1, 'EVENTO'),
(2, 'INICIO'), (2, 'BUSQUEDA'),
(3, 'INICIO'), (3, 'COMUNIDAD'),
(4, 'INICIO'), (4, 'BUSQUEDA');

-- publicado_en define el orden de los eventos recientes y autor_id quien lo publico (1 = admin)
INSERT INTO eventos (id, nombre, videojuego, categoria, modalidad, pais, ciudad, direccion, enlace_acceso, fecha_hora,
                     organizador, descripcion, requisitos, inscripcion, cupos, estacionamiento, comida, alojamiento,
                     locomocion, destacado, visitas, publicado_en, autor_id) VALUES
(1, 'Copa Andina de Valorant', 'Valorant', 'Torneo', 'PRESENCIAL', 'Chile', 'Santiago', 'Av. Matta 1250, Santiago Centro', NULL,
 '2027-01-09 10:00:00', 'Liga Gamer Chile',
 'Torneo 5v5 abierto para equipos amateur. Fase de grupos el sábado y playoffs el domingo con transmisión en vivo.',
 'Equipos de 5 jugadores mayores de 16 años. Cuenta de Valorant nivel 20 o superior.',
 'Inscripción por equipo en la mesa de acreditación o con el formulario del organizador. Valor $10.000 por equipo.',
 32, 1, 1, 0, 'Metro Línea 2, estación Franklin', 1, 120, NOW() - INTERVAL 9 DAY, 1),
(2, 'GameFest Valparaíso', 'Multijuego', 'Convención', 'PRESENCIAL', 'Chile', 'Valparaíso', 'Av. Errázuriz 1834, Valparaíso', NULL,
 '2027-01-23 11:00:00', 'Productora PixelSur',
 'Dos días de stands, preventas, charlas de desarrollo de videojuegos y zona de juegos libres.',
 'Entrada general para todo público. Menores de 14 años deben ir acompañados de un adulto.',
 'Entradas en boletería del recinto o en preventa online. General $8.000, estudiantes $5.000.',
 1500, 1, 1, 1, 'Metro Valparaíso, estación Bellavista', 1, 95, NOW() - INTERVAL 8 DAY, 1),
(3, 'LAN Party Concepción 48h', 'Counter-Strike 2', 'LAN Party', 'PRESENCIAL', 'Chile', 'Concepción', 'Calle Barros Arana 980, Concepción', NULL,
 '2027-01-30 18:00:00', 'Comunidad LAN Biobío',
 'Trae tu PC y juega 48 horas seguidas. Incluye red cableada, zonas de descanso y minitorneos.',
 'Llevar computador propio, audífonos y cable de red. Mayores de 18 años.',
 'Cupos por persona con pago previo de $15.000. Se confirma por correo con un código QR.',
 80, 0, 1, 1, 'Biotrén, estación Concepción', 0, 64, NOW() - INTERVAL 7 DAY, 1),
(4, 'Noche Retro Arcade', 'Street Fighter II', 'Retro', 'PRESENCIAL', 'Chile', 'Santiago', 'Av. Providencia 2124, Providencia', NULL,
 '2027-02-12 19:30:00', 'Retro Club Santiago',
 'Máquinas arcade y consolas clásicas en modo libre. Concurso de récords en juegos de los 80 y 90.',
 'Abierto a todo público. Los concursos de récords son para mayores de 12 años.',
 'Entrada liberada con inscripción previa para controlar el aforo.',
 150, 0, 1, 0, 'Metro Línea 1, estación Los Leones', 0, 41, NOW() - INTERVAL 6 DAY, 1),
(5, 'Copa Online LoL Latam Sur', 'League of Legends', 'Torneo', 'ONLINE', 'Chile', 'Santiago', NULL, 'https://example.com/gamerzone/copa-lol',
 '2027-01-02 16:00:00', 'Liga Gamer Chile',
 'Torneo online 5v5 para el servidor LAS. Partidas al mejor de 3 con casters en vivo.',
 'Equipos de 5 titulares y 1 suplente. Cuentas nivel 30 en el servidor LAS. Discord obligatorio.',
 'Inscripción gratuita por equipo. El enlace de las salas se envía 24 horas antes del torneo.',
 64, 0, 0, 0, NULL, 1, 150, NOW() - INTERVAL 5 DAY, 1),
(6, 'Cosplay & Games Viña', 'Tekken 8', 'Cosplay', 'PRESENCIAL', 'Chile', 'Viña del Mar', 'Av. San Martín 199, Viña del Mar', NULL,
 '2027-01-16 12:00:00', 'Otaku Fest Producciones',
 'Concurso de cosplay, pasarela temática y torneos casuales de juegos de pelea.',
 'El concurso de cosplay exige traje hecho por el participante. Torneo de Tekken abierto a todos.',
 'Entradas en boletería. Inscripción al concurso de cosplay hasta una semana antes.',
 800, 1, 1, 1, 'Metro Valparaíso, estación Viña del Mar', 1, 88, NOW() - INTERVAL 4 DAY, 1),
(7, 'Torneo Regional de EA FC', 'EA Sports FC', 'Torneo', 'PRESENCIAL', 'Chile', 'La Serena', 'Av. Francisco de Aguirre 0350, La Serena', NULL,
 '2027-02-06 15:00:00', 'Liga Gamer Chile',
 'Eliminación directa 1v1 en consola. Inscripción por orden de llegada, cupos limitados.',
 'Mayores de 14 años. Se juega con los controles del evento, se permite llevar el propio.',
 'Inscripción el mismo día desde las 13:00 hrs. Valor $3.000.',
 64, 1, 1, 0, 'Buses urbanos líneas 1 y 4', 0, 37, NOW() - INTERVAL 3 DAY, 1),
(8, 'Buenos Aires Gaming Week', 'Multijuego', 'Convención', 'PRESENCIAL', 'Argentina', 'Buenos Aires', 'Av. Sarmiento 2704, Palermo', NULL,
 '2027-02-20 10:00:00', 'Gaming Week Producciones',
 'Una semana de lanzamientos, torneos y charlas con estudios de toda Latinoamérica.',
 'Entrada general para todo público.',
 'Entradas por día o abono semanal en la boletería del predio.',
 5000, 1, 1, 1, 'Subte Línea D, estación Plaza Italia', 0, 73, NOW() - INTERVAL 2 DAY, 1),
(9, 'Lima Fortnite Cup', 'Fortnite', 'Torneo', 'ONLINE', 'Perú', 'Lima', NULL, 'https://example.com/gamerzone/fortnite-cup',
 '2027-03-06 18:00:00', 'Comunidad Gamer Lima',
 'Torneo online en dúos con modalidad battle royale y sistema de puntos por partida.',
 'Dúos de jugadores mayores de 13 años con cuenta de Epic Games verificada.',
 'Inscripción gratuita hasta el día anterior. Se envía el código de sala por correo.',
 100, 0, 0, 0, NULL, 0, 29, NOW() - INTERVAL 1 DAY, 1),
(10, 'Maratón Speedrun Solidaria', 'Minecraft', 'Maratón', 'ONLINE', 'Chile', 'Santiago', NULL, 'https://example.com/gamerzone/speedrun',
 '2027-03-13 12:00:00', 'Speedrunners Chile',
 'Doce horas de speedruns en vivo para reunir donaciones a una fundación infantil.',
 'Para participar como runner hay que enviar un video previo con tu mejor tiempo.',
 'Espectadores sin inscripción. Runners postulan con formulario hasta el 1 de marzo.',
 NULL, 0, 0, 0, NULL, 0, 18, NOW(), 1);

INSERT INTO evento_expositores (evento_id, orden, expositor) VALUES
(1, 0, 'Coach Rayo (ex jugador pro)'), (1, 1, 'Equipo Cóndores eSports'),
(2, 0, 'Estudio Indie Pudú Games'), (2, 1, 'Asociación de Desarrolladores de Videojuegos'),
(3, 0, 'Técnicos de redes invitados'),
(4, 0, 'Coleccionista Don Joystick'),
(5, 0, 'Casters de la Liga Gamer Chile'),
(6, 0, 'Jurado internacional de cosplay'), (6, 1, 'Comunidad FGC Chile'),
(7, 0, 'Caster invitado del norte'),
(8, 0, 'Estudios indie de Latinoamérica'), (8, 1, 'Streamers invitados'),
(9, 0, 'Streamers de la comunidad limeña'),
(10, 0, 'Runners de la comunidad chilena');

INSERT INTO evento_fotos (evento_id, orden, foto) VALUES
(1, 0, 'copa-valorant-1.svg'), (1, 1, 'copa-valorant-2.svg'),
(2, 0, 'gamefest-1.svg'), (2, 1, 'gamefest-2.svg'),
(3, 0, 'lan-concepcion-1.svg'), (3, 1, 'lan-concepcion-2.svg'),
(4, 0, 'retro-arcade-1.svg'), (4, 1, 'retro-arcade-2.svg'),
(5, 0, 'copa-lol-1.svg'), (5, 1, 'copa-lol-2.svg'),
(6, 0, 'cosplay-vina-1.svg'), (6, 1, 'cosplay-vina-2.svg'),
(7, 0, 'ea-fc-1.svg'), (7, 1, 'ea-fc-2.svg'),
(8, 0, 'ba-gaming-1.svg'), (8, 1, 'ba-gaming-2.svg'),
(9, 0, 'fortnite-cup-1.svg'), (9, 1, 'fortnite-cup-2.svg'),
(10, 0, 'speedrun-1.svg'), (10, 1, 'speedrun-2.svg');

INSERT INTO comentarios (evento_id, usuario_id, texto, creado_en) VALUES
(1, 2, 'Vamos con mi equipo, ¿alguien sabe si hay zona para practicar antes?', NOW() - INTERVAL 2 DAY),
(1, 3, 'El año pasado estuvo muy bien organizado, lo recomiendo.', NOW() - INTERVAL 1 DAY),
(2, 2, 'Ojalá traigan preventas de juegos indie.', NOW() - INTERVAL 3 DAY),
(5, 3, '¿Se puede participar con cuenta de otro servidor?', NOW() - INTERVAL 1 DAY);

INSERT INTO valoraciones (evento_id, usuario_id, estrellas, actualizado_en) VALUES
(1, 2, 5, NOW()), (1, 3, 4, NOW()),
(2, 2, 4, NOW()), (2, 3, 5, NOW()),
(5, 3, 3, NOW());

INSERT INTO compartidos (evento_id, usuario_id, mensaje, compartido_en) VALUES
(1, 2, 'Buscamos un quinto jugador para el equipo', NOW() - INTERVAL 1 DAY),
(6, 3, 'Este año voy de cosplay', NOW() - INTERVAL 5 HOUR);

-- Comentario de ejemplo que quedo en revision por el filtro de moderacion
INSERT INTO comentarios (evento_id, usuario_id, texto, creado_en, estado, motivo) VALUES
(5, 2, 'Vendo cuentas robadas con todos los campeones, escríbanme', NOW() - INTERVAL 3 HOUR, 'PENDIENTE', 'Puede contener contenido ilegal');

-- Se compara la palabra completa y sin tildes, por eso "computadora" o "disputa" no quedan en revision
INSERT INTO palabras_bloqueadas (termino, categoria) VALUES
('idiota', 'OFENSIVO'), ('imbécil', 'OFENSIVO'), ('estúpido', 'OFENSIVO'), ('estúpida', 'OFENSIVO'),
('tarado', 'OFENSIVO'), ('mierda', 'OFENSIVO'), ('puta', 'OFENSIVO'), ('culiao', 'OFENSIVO'),
('conchetumare', 'OFENSIVO'), ('ctm', 'OFENSIVO'), ('maricón', 'OFENSIVO'), ('aweonao', 'OFENSIVO'),
('malparido', 'OFENSIVO'),
('cuentas robadas', 'ILEGAL'), ('vendo cuentas', 'ILEGAL'), ('vendo hacks', 'ILEGAL'), ('vendo cheats', 'ILEGAL'),
('hackear cuentas', 'ILEGAL'), ('keys piratas', 'ILEGAL'), ('tarjetas clonadas', 'ILEGAL');

-- Eventos donde estaran presentes las marcas de HyperByte
INSERT INTO banner_eventos (banner_id, evento_id) VALUES
(1, 1), (1, 2), (1, 6),
(2, 3);
