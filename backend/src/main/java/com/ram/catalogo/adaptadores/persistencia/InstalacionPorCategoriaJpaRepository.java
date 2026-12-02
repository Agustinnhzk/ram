package com.ram.catalogo.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Consultas propias (no findById): así pasan siempre por el filtro de taller de Hibernate (ADR-005). */
interface InstalacionPorCategoriaJpaRepository extends JpaRepository<InstalacionPorCategoriaJpaEntity, UUID> {

    @Query("select i from InstalacionPorCategoriaJpaEntity i")
    List<InstalacionPorCategoriaJpaEntity> todas();

    @Query("select i from InstalacionPorCategoriaJpaEntity i where i.categoriaId = :categoria")
    Optional<InstalacionPorCategoriaJpaEntity> buscarPorCategoria(@Param("categoria") UUID categoria);
}
