package com.ram.trafico.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Consultas propias (no findById): así pasan siempre por el filtro de taller de Hibernate (ADR-005). */
interface CodigoQrJpaRepository extends JpaRepository<CodigoQrJpaEntity, UUID> {

    @Query("select c from CodigoQrJpaEntity c order by c.codigo")
    List<CodigoQrJpaEntity> todos();

    @Query("select c from CodigoQrJpaEntity c where c.codigo = :codigo")
    Optional<CodigoQrJpaEntity> buscarPorCodigo(@Param("codigo") String codigo);
}
