package com.duoc.gamerzone.web.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

// Redireccion de HTTP a HTTPS del perfil vm
class HttpsConfigTest {

    private final HttpsConfig config = new HttpsConfig();

    @Test
    void peticionHttpRedirigeAlDominioConHttps() throws Exception {
        var filtro = config.redireccionHttps("gamerzone.test").getFilter();
        var req = new MockHttpServletRequest("GET", "/eventos/buscar");
        req.setQueryString("nombre=copa");
        var res = new MockHttpServletResponse();
        var cadena = new MockFilterChain();
        filtro.doFilter(req, res, cadena);
        assertEquals(301, res.getStatus());
        assertEquals("https://gamerzone.test/eventos/buscar?nombre=copa", res.getHeader("Location"));
        assertNull(cadena.getRequest());
    }

    @Test
    void peticionHttpsSigueNormal() throws Exception {
        var filtro = config.redireccionHttps("gamerzone.test").getFilter();
        var req = new MockHttpServletRequest("GET", "/eventos/home");
        req.setSecure(true);
        var res = new MockHttpServletResponse();
        var cadena = new MockFilterChain();
        filtro.doFilter(req, res, cadena);
        assertEquals(200, res.getStatus());
        assertNotNull(cadena.getRequest());

        var sinQuery = new MockHttpServletRequest("GET", "/eventos/home");
        var res2 = new MockHttpServletResponse();
        filtro.doFilter(sinQuery, res2, new MockFilterChain());
        assertEquals("https://gamerzone.test/eventos/home", res2.getHeader("Location"));
    }

    @Test
    void agregaElConectorHttp() {
        var factory = new TomcatServletWebServerFactory();
        config.conectorHttp(8090).customize(factory);
        assertEquals(1, factory.getAdditionalConnectors().size());
        assertEquals(8090, factory.getAdditionalConnectors().get(0).getPort());
    }
}
