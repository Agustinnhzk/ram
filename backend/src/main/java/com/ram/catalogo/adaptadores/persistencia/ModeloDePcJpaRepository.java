package com.ram.catalogo.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Consultas propias (no findById): así pasan siempre por el filtro de taller de Hibernate (ADR-005). */
interface ModeloDePcJpaRepository extends JpaRepository<ModeloDePcJpaEntity, UUID> {

    @Query("select m from ModeloDePcJpaEntity m order by m.posicion")
    List<ModeloDePcJpaEntity> todos();

    @Query("select m from ModeloDePcJpaEntity m where m.id = :id")
    Optional<ModeloDePcJpaEntity> buscarPorId(@Param("id") UUID id);

    @Query("select m from ModeloDePcJpaEntity m where m.slug = :slug")
    Optional<ModeloDePcJpaEntity> buscarPorSlug(@Param("slug") String slug);
}
