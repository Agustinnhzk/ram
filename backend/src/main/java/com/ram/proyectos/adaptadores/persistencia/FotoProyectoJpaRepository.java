package com.ram.proyectos.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface FotoProyectoJpaRepository extends JpaRepository<FotoProyectoJpaEntity, UUID> {

    @Query("select f from FotoProyectoJpaEntity f where f.proyectoId = :proyecto order by f.posicion")
    List<FotoProyectoJpaEntity> deProyecto(@Param("proyecto") UUID proyecto);

    @Query("select f from FotoProyectoJpaEntity f order by f.proyectoId, f.posicion")
    List<FotoProyectoJpaEntity> todas();

    @Query("select f from FotoProyectoJpaEntity f where f.id = :id")
    Optional<FotoProyectoJpaEntity> buscarPorId(@Param("id") UUID id);
}
