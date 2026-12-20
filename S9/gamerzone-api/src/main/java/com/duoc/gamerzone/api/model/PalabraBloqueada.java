package com.duoc.gamerzone.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Entidad PalabraBloqueada - tabla PALABRAS_BLOQUEADAS. Terminos que mandan un comentario a revision
@Entity
@Table(name = "palabras_bloqueadas")
public class PalabraBloqueada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String termino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CategoriaPalabra categoria;

    protected PalabraBloqueada() {
    }

    public PalabraBloqueada(String termino, CategoriaPalabra categoria) {
        this.termino = termino;
        this.categoria = categoria;
    }

    public Long getId() { return id; }
    public String getTermino() { return termino; }
    public CategoriaPalabra getCategoria() { return categoria; }
}
