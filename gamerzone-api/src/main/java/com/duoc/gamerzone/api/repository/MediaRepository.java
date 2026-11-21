package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.dto.MediaDto;
import com.duoc.gamerzone.api.model.Media;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Repositorio JPA de Media. El listado no carga los bytes de los archivos
public interface MediaRepository extends JpaRepository<Media, Long> {

    @Query("select new com.duoc.gamerzone.api.dto.MediaDto(m.id, m.tipo) from Media m where m.evento.id = :eventoId order by m.id")
    List<MediaDto> listar(@Param("eventoId") Long eventoId);

    long countByEventoId(Long eventoId);

    @Modifying
    @Query("delete from Media m where m.evento.id = :eventoId")
    void borrarDeEvento(@Param("eventoId") Long eventoId);
}
