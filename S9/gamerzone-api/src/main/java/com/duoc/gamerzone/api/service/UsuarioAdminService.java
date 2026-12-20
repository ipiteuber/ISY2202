package com.duoc.gamerzone.api.service;

import com.duoc.gamerzone.api.dto.UsuarioAdminDto;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import com.duoc.gamerzone.api.repository.UsuarioRepository;
import com.duoc.gamerzone.api.security.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Gestion de usuarios y administradores del sitio (solo ADMIN)
@Service
public class UsuarioAdminService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenService refreshTokens;

    public UsuarioAdminService(UsuarioRepository usuarioRepository, RefreshTokenService refreshTokens) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokens = refreshTokens;
    }

    @Transactional(readOnly = true)
    public List<UsuarioAdminDto> listar() {
        return usuarioRepository.findAllByOrderByIdAsc().stream().map(UsuarioAdminDto::de).toList();
    }

    @Transactional
    public UsuarioAdminDto cambiarRol(Long id, Rol rol, String administrador) {
        Usuario u = buscar(id);
        if (u.getUsername().equalsIgnoreCase(administrador)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes cambiar tu propio rol");
        }
        if (u.getRol() == Rol.ADMIN && rol != Rol.ADMIN && u.isActivo()) {
            validarQueQuedeOtroAdmin();
        }
        u.setRol(rol);
        return UsuarioAdminDto.de(u);
    }

    @Transactional
    public UsuarioAdminDto cambiarActivo(Long id, boolean activo, String administrador) {
        Usuario u = buscar(id);
        if (u.getUsername().equalsIgnoreCase(administrador)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes desactivar tu propia cuenta");
        }
        if (!activo && u.getRol() == Rol.ADMIN && u.isActivo()) {
            validarQueQuedeOtroAdmin();
        }
        u.setActivo(activo);
        // Una cuenta desactivada no puede seguir renovando su sesion
        if (!activo) {
            refreshTokens.revocarTodos(u.getId());
        }
        return UsuarioAdminDto.de(u);
    }

    // El sitio nunca puede quedar sin un administrador activo
    private void validarQueQuedeOtroAdmin() {
        if (usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe quedar al menos un administrador activo");
        }
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
