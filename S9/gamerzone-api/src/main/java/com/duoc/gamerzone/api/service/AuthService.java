package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.LoginRequest;
import com.duoc.gamerzone.api.dto.LoginResponse;
import com.duoc.gamerzone.api.dto.RegistroRequest;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import com.duoc.gamerzone.api.security.IntentosLogin;
import com.duoc.gamerzone.api.security.JwtService;
import com.duoc.gamerzone.api.security.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Locale;

// Servicio de login, renovacion de sesion y registro de usuarios
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final IntentosLogin intentosLogin;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService,
                       RefreshTokenService refreshTokens, UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder, IntentosLogin intentosLogin) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.intentosLogin = intentosLogin;
    }

    // Valida usuario y clave, lanza 401 si no calzan y 429 si el usuario esta bloqueado
    @Transactional
    public LoginResponse login(LoginRequest request) {
        if (intentosLogin.estaBloqueado(request.username())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos fallidos. Espera 2 minutos y vuelve a intentar");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (DisabledException e) {
            throw e;
        } catch (AuthenticationException e) {
            intentosLogin.registrarFallo(request.username());
            throw e;
        }
        intentosLogin.limpiar(request.username());

        Usuario usuario = usuarioRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));
        return respuesta(refreshTokens.emitir(usuario));
    }

    // Entrega un token de acceso nuevo y rota el refresh token
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public LoginResponse renovar(String refreshToken) {
        return respuesta(refreshTokens.renovar(refreshToken));
    }

    public void cerrarSesion(String refreshToken) {
        refreshTokens.cerrar(refreshToken);
    }

    private LoginResponse respuesta(RefreshTokenService.Emitido refresh) {
        Usuario u = refresh.usuario();
        String rol = u.getRol().name();
        Instant expira = jwtService.calcularExpiracion();
        String token = jwtService.generarToken(u.getUsername(), rol, expira);
        return new LoginResponse(token, "Bearer", u.getUsername(), rol, expira, refresh.valor(), refresh.expira());
    }

    @Transactional
    public void registrar(RegistroRequest request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese nombre de usuario ya existe");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.username());
        usuario.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        usuario.setNombre(request.nombre().trim());
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        // El registro publico nunca crea ADMIN
        if (request.esEmpresa()) {
            usuario.setRol(Rol.EMPRESA);
            usuario.setEmpresa(request.empresa().trim());
        } else {
            usuario.setRol(Rol.USER);
        }
        usuario.setNombreJugador(request.username());
        usuarioRepository.save(usuario);
    }
}
