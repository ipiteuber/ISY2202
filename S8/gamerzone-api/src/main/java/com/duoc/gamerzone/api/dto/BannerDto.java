package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Banner;

// Banner que se muestra en el inicio
public record BannerDto(String marca, String slogan, String color) {

    public static BannerDto de(Banner b) {
        return new BannerDto(b.getMarca(), b.getSlogan(), b.getColor());
    }
}
