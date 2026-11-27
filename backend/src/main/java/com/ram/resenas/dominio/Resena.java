package com.ram.resenas.dominio;

import com.ram.resenas.ResenaNueva;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Una reseña de un cliente, con sus reglas. Los mensajes de error se le muestran a la persona. */
public final class Resena {

    static final int AUTOR_MAXIMO = 60;
    static final int TEXTO_MAXIMO = 1000;

    private final UUID id;
    private final Instant creadaEn;
    private String autor;
    private int estrellas;
    private String texto;
    private LocalDate fecha;
    private boolean publicada;

    /** Para reconstruirla desde la base (ya validada). */
    public Resena(UUID id, String autor, int estrellas, String texto, LocalDate fecha, boolean publicada, Instant creadaEn) {
        this.id = Objects.requireNonNull(id);
        this.autor = autor;
        this.estrellas = estrellas;
        this.texto = texto;
        this.fecha = fecha;
        this.publicada = publicada;
        this.creadaEn = Objects.requireNonNull(creadaEn);
    }

    public static Resena nueva(ResenaNueva datos, LocalDate hoy, Instant ahora) {
        Resena r = new Resena(UUID.randomUUID(), null, 0, null, null, false, ahora);
        r.editar(datos, hoy);
        return r;
    }

    public void editar(ResenaNueva datos, LocalDate hoy) {
        Objects.requireNonNull(datos, "Faltan los datos de la reseña");
        String autorLimpio = obligatorio(datos.autor(), "el nombre de quien la escribió", AUTOR_MAXIMO);
        String textoLimpio = obligatorio(datos.texto(), "el texto de la reseña", TEXTO_MAXIMO);
        if (datos.estrellas() < 1 || datos.estrellas() > 5) {
            throw new IllegalArgumentException("Las estrellas van de 1 a 5");
        }
        LocalDate cuando = datos.fecha() == null ? hoy : datos.fecha();
        if (cuando.isAfter(hoy)) {
            throw new IllegalArgumentException("La fecha no puede ser futura");
        }
        this.autor = autorLimpio;
        this.texto = textoLimpio;
        this.estrellas = datos.estrellas();
        this.fecha = cuando;
        this.publicada = datos.publicada();
    }

    private static String obligatorio(String valor, String campo, int maximo) {
        String limpio = valor == null ? "" : valor.strip();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("Falta " + campo);
        }
        if (limpio.length() > maximo) {
            throw new IllegalArgumentException("El campo " + campo + " no puede superar " + maximo + " caracteres");
        }
        return limpio;
    }

    public UUID id() {
        return id;
    }

    public String autor() {
        return autor;
    }

    public int estrellas() {
        return estrellas;
    }

    public String texto() {
        return texto;
    }

    public LocalDate fecha() {
        return fecha;
    }

    public boolean publicada() {
        return publicada;
    }

    public Instant creadaEn() {
        return creadaEn;
    }
}
