package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

// Repositorio JPA de Valoracion
public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {

    Optional<Valoracion> findByEventoIdAndUsuarioUsername(Long eventoId, String username);

    @Query("select avg(v.estrellas) from Valoracion v where v.evento.id = :eventoId")
    Double promedio(@Param("eventoId") Long eventoId);

    long countByEventoId(Long eventoId);

    @Modifying
    @Query("delete from Valoracion v where v.evento.id = :eventoId")
    void borrarDeEvento(@Param("eventoId") Long eventoId);
}
