package com.duoc.gamerzone.web.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import com.duoc.gamerzone.web.api.ApiClient;
import com.duoc.gamerzone.web.api.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;

class HomeControllerTest {

    private final ApiClient api = mock(ApiClient.class);
    private final HomeController controller = new HomeController(api);

    @Test
    void anonimoNoVeLoQueComparteLaComunidad() {
        ExtendedModelMap model = new ExtendedModelMap();
        var anonimo = new AnonymousAuthenticationToken("k", "anon", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        assertThat(controller.home(model, anonimo)).isEqualTo("home");
        controller.home(new ExtendedModelMap(), null);
        assertThat(model).containsKeys("recientes", "populares", "banners").doesNotContainKey("compartidos");
        verify(api, never()).compartidosRecientes(anyInt());
    }

    @Test
    void conSesionVeLosCompartidos() {
        when(api.compartidosRecientes(6)).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();
        controller.home(model, new UsernamePasswordAuthenticationToken("gamer1", null, List.of()));
        assertThat(model).containsKey("compartidos");
        assertThat(controller.login()).isEqualTo("login");
    }
}
