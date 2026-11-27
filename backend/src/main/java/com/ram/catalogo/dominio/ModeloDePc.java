package com.ram.catalogo.dominio;

import com.ram.catalogo.ProductoId;
import com.ram.catalogo.TipoComponente;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Una PC prearmada de Armá tu PC (ADR-019). El slug y la posición son fijos; el nombre, el texto y las piezas
 * los elige el Dueño. Que cada pieza sea un componente de su tipo lo revisa el servicio (necesita el catálogo).
 */
public final class ModeloDePc {

    static final int NOMBRE_MAXIMO = 60;
    static final int DESCRIPCION_MAXIMA = 300;

    private final UUID id;
    private final String slug;
    private final int posicion;
    private String nombre;
    private String descripcion;
    private final Map<TipoComponente, ProductoId> piezas = new EnumMap<>(TipoComponente.class);

    /** Para reconstruirlo desde la base. */
    public ModeloDePc(UUID id, String slug, int posicion, String nombre, String descripcion, Map<TipoComponente, ProductoId> piezas) {
        this.id = Objects.requireNonNull(id);
        this.slug = Objects.requireNonNull(slug);
        this.posicion = posicion;
        this.nombre = nombre;
        this.descripcion = descripcion;
        ponerPiezas(piezas);
    }

    /** @throws IllegalArgumentException con un mensaje para mostrar, si falta el nombre o un texto es muy largo */
    public void editar(String nombre, String descripcion, Map<TipoComponente, ProductoId> piezas) {
        this.nombre = Texto.obligatorio(nombre, "el nombre", NOMBRE_MAXIMO);
        this.descripcion = Texto.opcional(descripcion, "la descripción", DESCRIPCION_MAXIMA);
        ponerPiezas(piezas);
    }

    /** Las nulas no se guardan: un tipo sin entrada es una pieza vacía. */
    private void ponerPiezas(Map<TipoComponente, ProductoId> nuevas) {
        piezas.clear();
        if (nuevas != null) {
            nuevas.forEach((tipo, producto) -> {
                if (tipo != null && producto != null) {
                    piezas.put(tipo, producto);
                }
            });
        }
    }

    public UUID id() {
        return id;
    }

    public String slug() {
        return slug;
    }

    public int posicion() {
        return posicion;
    }

    public String nombre() {
        return nombre;
    }

    public String descripcion() {
        return descripcion;
    }

    /** En el orden de Armá tu PC (el del enum). */
    public Map<TipoComponente, ProductoId> piezas() {
        return Collections.unmodifiableMap(piezas);
    }
}
