package com.ram.catalogo.adaptadores.persistencia;

import com.ram.catalogo.Cuestionario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.TenantId;

import java.util.UUID;

/** La tabla instalacion_por_categoria (V19). Una fila por categoría configurada. */
@Entity
@Table(name = "instalacion_por_categoria")
class InstalacionPorCategoriaJpaEntity {

    @Id
    @Column(name = "categoria_id")
    private UUID categoriaId;

    @TenantId
    @Column(name = "taller_id", nullable = false, updatable = false)
    private UUID tallerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Cuestionario cuestionario;

    @Column
    private Long desde;

    protected InstalacionPorCategoriaJpaEntity() {
        // requerido por JPA
    }

    InstalacionPorCategoriaJpaEntity(UUID categoriaId) {
        this.categoriaId = categoriaId;
    }

    UUID categoriaId() {
        return categoriaId;
    }

    Cuestionario cuestionario() {
        return cuestionario;
    }

    Long desde() {
        return desde;
    }

    void actualizar(Cuestionario cuestionario, Long desde) {
        this.cuestionario = cuestionario;
        this.desde = desde;
    }
}
