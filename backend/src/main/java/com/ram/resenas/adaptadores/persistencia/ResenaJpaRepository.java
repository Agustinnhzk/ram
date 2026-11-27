package com.ram.resenas.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Consultas propias (no findById): así pasan siempre por el filtro de taller de Hibernate (ADR-005). */
interface ResenaJpaRepository extends JpaRepository<ResenaJpaEntity, UUID> {

    @Query("select r from ResenaJpaEntity r order by r.fecha desc, r.creadaEn desc")
    List<ResenaJpaEntity> todas();

    @Query("select r from ResenaJpaEntity r where r.id = :id")
    Optional<ResenaJpaEntity> buscarPorId(@Param("id") UUID id);
}
