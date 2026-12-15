package com.duoc.gamerzone.api.repository;

import com.duoc.gamerzone.api.model.CategoriaPalabra;
import com.duoc.gamerzone.api.model.PalabraBloqueada;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@PruebaRepositorio
class PalabraBloqueadaRepositoryTest {

    @Autowired
    private PalabraBloqueadaRepository repo;

    @Test
    void guardaTerminosSinRepetir() {
        repo.saveAndFlush(new PalabraBloqueada("idiota", CategoriaPalabra.OFENSIVO));
        assertThat(repo.findAll()).extracting("termino").containsExactly("idiota");
        assertThatThrownBy(() -> repo.saveAndFlush(new PalabraBloqueada("idiota", CategoriaPalabra.ILEGAL)))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
