package com.duoc.gamerzone.api.config;

import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Puerto HTTP solo para localhost, lo usa el sitio dentro de la VM
@Configuration
@ConditionalOnProperty("gamerzone.puerto-interno")
public class ConectorInternoConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> conectorInterno(
            @Value("${gamerzone.puerto-interno}") int puerto) {
        return factory -> {
            Connector interno = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            interno.setPort(puerto);
            interno.setProperty("address", "127.0.0.1");
            factory.addAdditionalConnectors(interno);
        };
    }
}
