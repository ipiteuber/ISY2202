package com.duoc.gamerzone.web.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Puerto HTTP extra en la VM que redirige todo al sitio con HTTPS
@Configuration
@ConditionalOnProperty("gamerzone.https.dominio")
public class HttpsConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> conectorHttp(
            @Value("${gamerzone.https.puerto-http:80}") int puertoHttp) {
        return factory -> {
            Connector http = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            http.setPort(puertoHttp);
            factory.addAdditionalConnectors(http);
        };
    }

    @Bean
    public FilterRegistrationBean<RedireccionHttps> redireccionHttps(@Value("${gamerzone.https.dominio}") String dominio) {
        FilterRegistrationBean<RedireccionHttps> registro = new FilterRegistrationBean<>(new RedireccionHttps(dominio));
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registro;
    }

    // Se redirige al dominio del certificado, aunque entren por la IP
    static class RedireccionHttps extends OncePerRequestFilter {

        private final String dominio;

        RedireccionHttps(String dominio) {
            this.dominio = dominio;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                throws ServletException, IOException {
            if (request.isSecure()) {
                chain.doFilter(request, response);
                return;
            }
            String query = request.getQueryString();
            String destino = "https://" + dominio + request.getRequestURI() + (query == null ? "" : "?" + query);
            response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
            response.setHeader(HttpHeaders.LOCATION, destino);
        }
    }
}
