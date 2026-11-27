package com.ram.resenas.adaptadores.config;

import com.ram.resenas.DatosResena;
import com.ram.resenas.ResenaNueva;
import com.ram.resenas.Resenas;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

class ResenasTransaccional implements Resenas {

    private final Resenas delegado;
    private final TransactionTemplate escritura;
    private final TransactionTemplate lectura;

    ResenasTransaccional(Resenas delegado, TransactionTemplate escritura, TransactionTemplate lectura) {
        this.delegado = delegado;
        this.escritura = escritura;
        this.lectura = lectura;
    }

    @Override
    public List<DatosResena> publicadas() {
        return lectura.execute(e -> delegado.publicadas());
    }

    @Override
    public List<DatosResena> todas() {
        return lectura.execute(e -> delegado.todas());
    }

    @Override
    public UUID crear(ResenaNueva datos) {
        return escritura.execute(e -> delegado.crear(datos));
    }

    @Override
    public void editar(UUID id, ResenaNueva datos) {
        escritura.executeWithoutResult(e -> delegado.editar(id, datos));
    }

    @Override
    public void borrar(UUID id) {
        escritura.executeWithoutResult(e -> delegado.borrar(id));
    }
}
