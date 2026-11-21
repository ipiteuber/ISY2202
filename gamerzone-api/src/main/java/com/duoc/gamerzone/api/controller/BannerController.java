package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.BannerDto;
import com.duoc.gamerzone.api.repository.BannerRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST de la publicidad del inicio
@RestController
@RequestMapping("/api/banners")
public class BannerController {

    private final BannerRepository bannerRepository;

    public BannerController(BannerRepository bannerRepository) {
        this.bannerRepository = bannerRepository;
    }

    @GetMapping
    public List<BannerDto> activos() {
        return bannerRepository.findByActivoTrue().stream().map(BannerDto::de).toList();
    }
}
