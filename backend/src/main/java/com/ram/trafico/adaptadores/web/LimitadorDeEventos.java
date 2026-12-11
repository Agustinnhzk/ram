package com.ram.trafico.adaptadores.web;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Para que no inflen los números: hasta 60 eventos por minuto por IP (una persona navegando manda uno por visita
 * y uno por clic de WhatsApp). La IP vive solo acá, en memoria, y nunca se guarda en la base (ADR-021).
 */
public class LimitadorDeEventos {

    static final int EVENTOS_POR_IP = 60;
    static final Duration VENTANA = Duration.ofMinutes(1);
    private static final int LIMPIAR_CADA = 1000;

    private final Clock reloj;
    private final Map<String, Deque<Instant>> eventosPorIp = new HashMap<>();
    private int operaciones;

    public LimitadorDeEventos(Clock reloj) {
        this.reloj = reloj;
    }

    /** Registra el intento y dice si se puede contar. */
    public synchronized boolean puedeRegistrar(String ip) {
        Instant ahora = reloj.instant();
        Instant desde = ahora.minus(VENTANA);
        if (++operaciones % LIMPIAR_CADA == 0) {
            eventosPorIp.values().removeIf(marcas -> marcas.isEmpty() || !marcas.peekLast().isAfter(desde));
        }
        Deque<Instant> marcas = eventosPorIp.computeIfAbsent(ip, k -> new ArrayDeque<>());
        while (!marcas.isEmpty() && !marcas.peekFirst().isAfter(desde)) {
            marcas.pollFirst();
        }
        if (marcas.size() >= EVENTOS_POR_IP) {
            return false;
        }
        marcas.addLast(ahora);
        return true;
    }
}
