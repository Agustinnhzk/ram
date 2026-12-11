package com.ram.proyectos.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ProyectoJpaRepository extends JpaRepository<ProyectoJpaEntity, UUID> {

    @Query("select t from ProyectoJpaEntity t order by t.fecha desc, t.creadoEn desc")
    List<ProyectoJpaEntity> todos();

    @Query("select t from ProyectoJpaEntity t where t.id = :id")
    Optional<ProyectoJpaEntity> buscarPorId(@Param("id") UUID id);

    @Query("select t from ProyectoJpaEntity t where t.slug = :slug")
    Optional<ProyectoJpaEntity> buscarPorSlug(@Param("slug") String slug);

    @Query("select count(t) > 0 from ProyectoJpaEntity t where t.slug = :slug")
    boolean existeSlug(@Param("slug") String slug);
}
