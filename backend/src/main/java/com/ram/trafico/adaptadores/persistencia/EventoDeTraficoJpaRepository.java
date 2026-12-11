package com.ram.trafico.adaptadores.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

interface EventoDeTraficoJpaRepository extends JpaRepository<EventoDeTraficoJpaEntity, UUID> {

    /** Cada fila: fuente, tipo, cantidad. El filtro de taller lo agrega Hibernate (ADR-005). */
    @Query("""
            select e.fuente, e.tipo, count(e) from EventoDeTraficoJpaEntity e
            where e.ocurridoEn >= :desde and e.ocurridoEn < :hasta
            group by e.fuente, e.tipo""")
    List<Object[]> contar(@Param("desde") Instant desde, @Param("hasta") Instant hasta);
}
