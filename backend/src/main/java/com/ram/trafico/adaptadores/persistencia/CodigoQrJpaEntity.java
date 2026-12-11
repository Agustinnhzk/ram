package com.ram.trafico.adaptadores.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.TenantId;

import java.time.Instant;
import java.util.UUID;

/** La tabla codigos_qr (V20). */
@Entity
@Table(name = "codigos_qr")
class CodigoQrJpaEntity {

    @Id
    private UUID id;

    @TenantId
    @Column(name = "taller_id", nullable = false, updatable = false)
    private UUID tallerId;

    @Column(nullable = false, updatable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 120)
    private String descripcion;

    @Column(nullable = false, length = 500)
    private String destino;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected CodigoQrJpaEntity() {
        // requerido por JPA
    }

    CodigoQrJpaEntity(UUID id, String codigo, Instant creadoEn) {
        this.id = id;
        this.codigo = codigo;
        this.creadoEn = creadoEn;
    }

    void actualizar(String descripcion, String destino) {
        this.descripcion = descripcion;
        this.destino = destino;
    }

    UUID id() {
        return id;
    }

    String codigo() {
        return codigo;
    }

    String descripcion() {
        return descripcion;
    }

    String destino() {
        return destino;
    }
}
