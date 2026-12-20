package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Repositorio JPA de Evento. La busqueda con filtros usa Specification
public interface EventoRepository extends JpaRepository<Evento, Long>, JpaSpecificationExecutor<Evento> {

    @Query("select distinct e.categoria from Evento e order by e.categoria")
    List<String> categorias();

    @Query("select distinct e.videojuego from Evento e order by e.videojuego")
    List<String> videojuegos();

    @Query("select distinct e.pais from Evento e order by e.pais")
    List<String> paises();

    @Query("select distinct e.ciudad from Evento e order by e.ciudad")
    List<String> ciudades();

    // Suma la visita directo en la BD
    @Modifying
    @Query("update Evento e set e.visitas = e.visitas + 1 where e.id = :id")
    void sumarVisita(@Param("id") Long id);
}
