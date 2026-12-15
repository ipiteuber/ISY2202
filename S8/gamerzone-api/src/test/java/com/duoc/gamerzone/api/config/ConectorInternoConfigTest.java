package com.duoc.gamerzone.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;

import static org.assertj.core.api.Assertions.assertThat;

class ConectorInternoConfigTest {

    @Test
    void elPuertoInternoSoloEscuchaEnLocalhost() {
        var factory = new TomcatServletWebServerFactory();
        new ConectorInternoConfig().conectorInterno(8080).customize(factory);
        var conector = factory.getAdditionalConnectors().get(0);
        assertThat(conector.getPort()).isEqualTo(8080);
        assertThat(String.valueOf(conector.getProperty("address"))).contains("127.0.0.1");
    }
}
