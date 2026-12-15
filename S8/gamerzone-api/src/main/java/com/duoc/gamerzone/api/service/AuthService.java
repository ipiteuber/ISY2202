package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.LoginRequest;
import com.duoc.gamerzone.api.dto.LoginResponse;
import com.duoc.gamerzone.api.dto.RegistroRequest;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import com.duoc.gamerzone.api.security.IntentosLogin;
import com.duoc.gamerzone.api.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

// Servicio de login y registro de usuarios
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final IntentosLogin intentosLogin;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService,
                       UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       IntentosLogin intentosLogin) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.intentosLogin = intentosLogin;
    }

    // Valida usuario y clave, lanza 401 si no calzan y 429 si el usuario esta bloqueado
    public LoginResponse login(LoginRequest request) {
        if (intentosLogin.estaBloqueado(request.username())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos fallidos. Espera 2 minutos y vuelve a intentar");
        }

        Authentication auth;
        try {
            auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (DisabledException e) {
            throw e;
        } catch (AuthenticationException e) {
            intentosLogin.registrarFallo(request.username());
            throw e;
        }
        intentosLogin.limpiar(request.username());

        String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        Instant expira = jwtService.calcularExpiracion();
        String token = jwtService.generarToken(auth.getName(), rol, expira);
        return new LoginResponse(token, "Bearer", auth.getName(), rol, expira);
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
        usuario.setEmail(request.email().trim().toLowerCase());
        usuario.setNombre(request.nombre().trim());
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        // El registro publico siempre crea USER
        usuario.setRol(Rol.USER);
        usuario.setNombreJugador(request.username());
        usuarioRepository.save(usuario);
    }
}
