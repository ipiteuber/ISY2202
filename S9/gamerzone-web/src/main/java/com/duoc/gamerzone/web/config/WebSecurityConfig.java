package com.duoc.gamerzone.web.config;

import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.security.ApiAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.CrossOriginEmbedderPolicyHeaderWriter.CrossOriginEmbedderPolicy;
import org.springframework.security.web.header.writers.CrossOriginOpenerPolicyHeaderWriter.CrossOriginOpenerPolicy;
import org.springframework.security.web.header.writers.CrossOriginResourcePolicyHeaderWriter.CrossOriginResourcePolicy;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

// Configuracion de Spring Security del sitio
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private static final String CSP = "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; "
            + "font-src 'self'; connect-src 'self'; object-src 'none'; base-uri 'self'; "
            + "form-action 'self'; frame-ancestors 'none'";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ApiAuthenticationProvider apiProvider,
                                                   ApiClient apiClient) throws Exception {
        RedirectStrategy redireccion = new DefaultRedirectStrategy();
        http
            .authenticationProvider(apiProvider)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/home", "/buscar", "/registro", "/login", "/error").permitAll()
                .requestMatchers("/css/**", "/img/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/empresa/**").hasRole("EMPRESA")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/home")
                // Mensaje distinto si la API no responde o el usuario quedo bloqueado.
                // La URL es siempre relativa al sitio, nunca sale de un dato del usuario
                .failureHandler((req, res, e) -> redireccion.sendRedirect(req, res, "/login?" + motivo(e)))
                .permitAll()
            )
            .logout(logout -> logout
                .addLogoutHandler((req, res, auth) -> apiClient.cerrarSesion(auth))
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .headers(h -> h
                .contentSecurityPolicy(csp -> csp.policyDirectives(CSP))
                .referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .crossOriginResourcePolicy(c -> c.policy(CrossOriginResourcePolicy.SAME_ORIGIN))
                .crossOriginOpenerPolicy(c -> c.policy(CrossOriginOpenerPolicy.SAME_ORIGIN))
                .crossOriginEmbedderPolicy(c -> c.policy(CrossOriginEmbedderPolicy.REQUIRE_CORP))
                .addHeaderWriter(new StaticHeadersWriter("Permissions-Policy",
                        "camera=(), microphone=(), geolocation=(), payment=()"))
            );

        return http.build();
    }

    // Parametro que usa login.html para mostrar el mensaje correcto
    static String motivo(AuthenticationException e) {
        if (e instanceof AuthenticationServiceException) {
            return "api";
        }
        if (e instanceof LockedException) {
            return "bloqueado";
        }
        if (e instanceof DisabledException) {
            return "desactivada";
        }
        return "error";
    }
}
