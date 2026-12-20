package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.Seccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Repositorio JPA de Banner
public interface BannerRepository extends JpaRepository<Banner, Long> {

    List<Banner> findByActivoTrue();

    @Query("select distinct b from Banner b join b.secciones s where b.activo = true and s = :seccion order by b.id")
    List<Banner> activosEnSeccion(@Param("seccion") Seccion seccion);

    @Query("select b from Banner b join b.eventos e where b.activo = true and e.id = :eventoId order by b.id")
    List<Banner> activosEnEvento(@Param("eventoId") Long eventoId);

    List<Banner> findByEmpresaUsernameOrderByIdAsc(String username);

    long countByEmpresaUsername(String username);

    List<Banner> findAllByOrderByIdAsc();
}
