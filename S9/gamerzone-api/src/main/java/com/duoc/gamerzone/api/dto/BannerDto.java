package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Banner;

// Publicidad que se muestra en el sitio
public record BannerDto(String marca, String slogan, String color, String empresa) {

    public static BannerDto de(Banner b) {
        String empresa = b.getEmpresa() == null ? null : b.getEmpresa().nombreComercial();
        return new BannerDto(b.getMarca(), b.getSlogan(), b.getColor(), empresa);
    }
}
