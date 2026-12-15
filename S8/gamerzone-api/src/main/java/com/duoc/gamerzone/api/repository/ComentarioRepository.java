package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.EstadoComentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Repositorio JPA de Comentario
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    // Los publicados mas los propios del usuario, aunque esten en revision
    @Query("select c from Comentario c join fetch c.usuario u where c.evento.id = :eventoId "
            + "and (c.estado = com.duoc.gamerzone.api.model.EstadoComentario.PUBLICADO or u.username = :username) "
            + "order by c.creadoEn desc")
    List<Comentario> visibles(@Param("eventoId") Long eventoId, @Param("username") String username);

    @Query("select c from Comentario c join fetch c.usuario join fetch c.evento where c.estado = :estado order by c.creadoEn desc")
    List<Comentario> porEstado(@Param("estado") EstadoComentario estado);

    @Modifying
    @Query("delete from Comentario c where c.evento.id = :eventoId")
    void borrarDeEvento(@Param("eventoId") Long eventoId);
}
