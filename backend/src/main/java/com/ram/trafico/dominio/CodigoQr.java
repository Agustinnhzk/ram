package com.ram.trafico.dominio;

import java.util.Objects;
import java.util.UUID;

/** Un QR o link corto. El código no cambia nunca: está impreso en folletos y stickers. */
public final class CodigoQr {

    private final UUID id;
    private final String codigo;
    private String descripcion;
    private String destino;

    public CodigoQr(UUID id, String codigo, String descripcion, String destino) {
        this.id = Objects.requireNonNull(id);
        this.codigo = Objects.requireNonNull(codigo);
        this.descripcion = descripcion;
        this.destino = destino;
    }

    public static CodigoQr nuevo(String codigo, String descripcion, String destino) {
        CodigoQr qr = new CodigoQr(UUID.randomUUID(), Validaciones.codigo(codigo), "", "/");
        qr.editar(descripcion, destino);
        return qr;
    }

    public void editar(String descripcion, String destino) {
        String d = Validaciones.descripcion(descripcion);
        String a = Validaciones.destino(destino);
        this.descripcion = d;
        this.destino = a;
    }

    public UUID id() {
        return id;
    }

    public String codigo() {
        return codigo;
    }

    public String descripcion() {
        return descripcion;
    }

    public String destino() {
        return destino;
    }
}
