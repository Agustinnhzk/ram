package com.ram.trafico.aplicacion;

import com.ram.trafico.TipoDeEvento;
import com.ram.trafico.dominio.EventoDeTrafico;

import java.time.Instant;
import java.util.List;

/** Puerto de salida: los eventos del taller actual. */
public interface TraficoRepositorio {

    void guardar(EventoDeTrafico evento);

    /** Cuántos eventos de cada tipo hubo por fuente, entre {@code desde} (incluido) y {@code hasta} (excluido). */
    List<Conteo> contar(Instant desde, Instant hasta);

    record Conteo(String fuente, TipoDeEvento tipo, long cantidad) {
    }
}
