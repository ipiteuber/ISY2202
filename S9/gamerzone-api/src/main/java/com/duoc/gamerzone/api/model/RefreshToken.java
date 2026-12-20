package com.duoc.gamerzone.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

// Entidad RefreshToken - tabla REFRESH_TOKENS. Solo se guarda el hash del token
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // SHA-256 en hexadecimal
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    // Todos los tokens que salen de un mismo login comparten familia
    @Column(nullable = false, length = 36)
    private String familia;

    @Column(name = "expira_en", nullable = false)
    private Instant expiraEn;

    @Column(nullable = false)
    private boolean revocado;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();

    protected RefreshToken() {
    }

    public RefreshToken(Usuario usuario, String tokenHash, String familia, Instant expiraEn) {
        this.usuario = usuario;
        this.tokenHash = tokenHash;
        this.familia = familia;
        this.expiraEn = expiraEn;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getTokenHash() { return tokenHash; }
    public String getFamilia() { return familia; }
    public Instant getExpiraEn() { return expiraEn; }
    public Instant getCreadoEn() { return creadoEn; }

    public boolean isRevocado() { return revocado; }
    public void revocar() { this.revocado = true; }

    public boolean vencido(Instant ahora) {
        return !expiraEn.isAfter(ahora);
    }
}
