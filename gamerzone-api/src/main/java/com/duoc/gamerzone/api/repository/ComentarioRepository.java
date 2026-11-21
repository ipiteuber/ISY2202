package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Repositorio JPA de Comentario
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    @Query("select c from Comentario c join fetch c.usuario where c.evento.id = :eventoId order by c.creadoEn desc")
    List<Comentario> deEvento(@Param("eventoId") Long eventoId);

    @Modifying
    @Query("delete from Comentario c where c.evento.id = :eventoId")
    void borrarDeEvento(@Param("eventoId") Long eventoId);
}
