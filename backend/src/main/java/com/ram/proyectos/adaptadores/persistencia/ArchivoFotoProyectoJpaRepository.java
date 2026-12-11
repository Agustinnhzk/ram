package com.ram.proyectos.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

interface ArchivoFotoProyectoJpaRepository extends JpaRepository<ArchivoFotoProyectoJpaEntity, UUID> {

    @Query("select a from ArchivoFotoProyectoJpaEntity a where a.fotoId = :id")
    Optional<ArchivoFotoProyectoJpaEntity> buscarPorId(@Param("id") UUID id);
}
