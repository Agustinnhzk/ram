package com.ram.trafico.adaptadores.persistencia;

import com.ram.trafico.TipoDeEvento;
import com.ram.trafico.aplicacion.TraficoRepositorio;
import com.ram.trafico.dominio.EventoDeTrafico;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
class TraficoRepositorioJpa implements TraficoRepositorio {

    private final EventoDeTraficoJpaRepository eventos;

    TraficoRepositorioJpa(EventoDeTraficoJpaRepository eventos) {
        this.eventos = eventos;
    }

    @Override
    public void guardar(EventoDeTrafico e) {
        eventos.save(new EventoDeTraficoJpaEntity(e.id(), e.tipo(), e.fuente(), e.pagina(), e.ocurridoEn()));
    }

    @Override
    public List<Conteo> contar(Instant desde, Instant hasta) {
        return eventos.contar(desde, hasta).stream()
                .map(f -> new Conteo((String) f[0], (TipoDeEvento) f[1], ((Number) f[2]).longValue()))
                .toList();
    }
}
