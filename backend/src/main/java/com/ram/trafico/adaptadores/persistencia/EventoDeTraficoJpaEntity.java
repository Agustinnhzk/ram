package com.ram.trafico.adaptadores.persistencia;

import com.ram.trafico.TipoDeEvento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.TenantId;

import java.time.Instant;
import java.util.UUID;

/** La tabla eventos_de_trafico (V20). Solo se insertan filas. */
@Entity
@Immutable
@Table(name = "eventos_de_trafico")
class EventoDeTraficoJpaEntity {

    @Id
    private UUID id;

    @TenantId
    @Column(name = "taller_id", nullable = false, updatable = false)
    private UUID tallerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoDeEvento tipo;

    @Column(nullable = false, length = 40)
    private String fuente;

    @Column(nullable = false, length = 200)
    private String pagina;

    @Column(name = "ocurrido_en", nullable = false)
    private Instant ocurridoEn;

    protected EventoDeTraficoJpaEntity() {
        // requerido por JPA
    }

    EventoDeTraficoJpaEntity(UUID id, TipoDeEvento tipo, String fuente, String pagina, Instant ocurridoEn) {
        this.id = id;
        this.tipo = tipo;
        this.fuente = fuente;
        this.pagina = pagina;
        this.ocurridoEn = ocurridoEn;
    }
}
