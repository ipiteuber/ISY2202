package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BannerDtoTest {

    @Test
    void seArmaDesdeElBannerSinEmpresa() {
        BannerDto dto = BannerDto.de(new Banner("NovaSeat", "Sillas", "#0ea5e9"));
        assertThat(dto).isEqualTo(new BannerDto("NovaSeat", "Sillas", "#0ea5e9", null));
    }

    @Test
    void muestraElNombreDeLaEmpresa() {
        Usuario empresa = Datos.usuario("hyperbyte", Rol.EMPRESA);
        empresa.setEmpresa("HyperByte SpA");
        Banner b = new Banner("HyperByte", "Periféricos", "#7c3aed");
        b.setEmpresa(empresa);
        assertThat(BannerDto.de(b).empresa()).isEqualTo("HyperByte SpA");
    }
}
