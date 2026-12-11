package com.ram.trafico.dominio;

import com.ram.trafico.TipoDeEvento;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Algo que pasó en la tienda. No dice quién: solo qué, de dónde vino, en qué página y cuándo. */
public record EventoDeTrafico(UUID id, TipoDeEvento tipo, String fuente, String pagina, Instant ocurridoEn) {

    public EventoDeTrafico {
        Objects.requireNonNull(id);
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(fuente);
        Objects.requireNonNull(pagina);
        Objects.requireNonNull(ocurridoEn);
    }

    /** Valida y limpia la fuente y la página. */
    public static EventoDeTrafico nuevo(TipoDeEvento tipo, String fuente, String pagina, Instant ahora) {
        return new EventoDeTrafico(UUID.randomUUID(), tipo, Validaciones.fuente(fuente), Validaciones.pagina(pagina), ahora);
    }
}
