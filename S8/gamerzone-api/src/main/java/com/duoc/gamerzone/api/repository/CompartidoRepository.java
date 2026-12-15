package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.Compartido;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Repositorio JPA de Compartido
public interface CompartidoRepository extends JpaRepository<Compartido, Long> {

    Optional<Compartido> findByEventoIdAndUsuarioUsername(Long eventoId, String username);

    @Query("select c from Compartido c join fetch c.evento join fetch c.usuario order by c.compartidoEn desc")
    List<Compartido> recientes(Pageable pagina);

    @Query("select c from Compartido c join fetch c.evento join fetch c.usuario u where u.username = :username order by c.compartidoEn desc")
    List<Compartido> deUsuario(@Param("username") String username);

    long countByEventoId(Long eventoId);

    @Modifying
    @Query("delete from Compartido c where c.evento.id = :eventoId")
    void borrarDeEvento(@Param("eventoId") Long eventoId);
}
