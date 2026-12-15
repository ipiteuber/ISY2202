package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Repositorio JPA de Banner
public interface BannerRepository extends JpaRepository<Banner, Long> {

    List<Banner> findByActivoTrue();
}
