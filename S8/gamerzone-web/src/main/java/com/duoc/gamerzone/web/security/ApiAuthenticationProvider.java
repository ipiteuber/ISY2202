package com.duoc.gamerzone.web.security;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.ApiNoDisponibleException;
import com.duoc.gamerzone.web.api.dto.LoginResponse;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

// Valida el login del sitio contra la API
@Component
public class ApiAuthenticationProvider implements AuthenticationProvider {

    private final ApiClient apiClient;

    public ApiAuthenticationProvider(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String username = authentication.getName();
        String password = String.valueOf(authentication.getCredentials());

        LoginResponse respuesta;
        try {
            respuesta = apiClient.login(username, password)
                    .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));
        } catch (ApiNoDisponibleException e) {
            throw new AuthenticationServiceException("API no disponible", e);
        } catch (ApiException e) {
            if (e.getStatus() == 429) {
                throw new LockedException(e.getMessage());
            }
            if (e.getStatus() == 403) {
                throw new DisabledException(e.getMessage());
            }
            throw new AuthenticationServiceException("Error en el login", e);
        }

        var auth = new UsernamePasswordAuthenticationToken(respuesta.username(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + respuesta.rol())));
        auth.setDetails(new TokenApi(respuesta.token(), respuesta.expiraEn()));
        return auth;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
