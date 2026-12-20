package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.PalabraBloqueada;
import org.springframework.data.jpa.repository.JpaRepository;

// Repositorio JPA de PalabraBloqueada
public interface PalabraBloqueadaRepository extends JpaRepository<PalabraBloqueada, Long> {
}
