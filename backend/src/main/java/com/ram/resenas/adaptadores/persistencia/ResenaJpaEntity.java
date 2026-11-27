package com.ram.resenas.adaptadores.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.TenantId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** La tabla resenas (V18). */
@Entity
@Table(name = "resenas")
class ResenaJpaEntity {

    @Id
    private UUID id;

    @TenantId
    @Column(name = "taller_id", nullable = false, updatable = false)
    private UUID tallerId;

    @Column(nullable = false, length = 60)
    private String autor;

    @Column(nullable = false)
    private int estrellas;

    @Column(nullable = false, length = 1000)
    private String texto;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private boolean publicada;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    protected ResenaJpaEntity() {
        // requerido por JPA
    }

    ResenaJpaEntity(UUID id, Instant creadaEn) {
        this.id = id;
        this.creadaEn = creadaEn;
    }

    void actualizar(String autor, int estrellas, String texto, LocalDate fecha, boolean publicada) {
        this.autor = autor;
        this.estrellas = estrellas;
        this.texto = texto;
        this.fecha = fecha;
        this.publicada = publicada;
    }

    UUID id() {
        return id;
    }

    String autor() {
        return autor;
    }

    int estrellas() {
        return estrellas;
    }

    String texto() {
        return texto;
    }

    LocalDate fecha() {
        return fecha;
    }

    boolean publicada() {
        return publicada;
    }

    Instant creadaEn() {
        return creadaEn;
    }
}
