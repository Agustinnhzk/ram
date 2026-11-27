package com.ram.catalogo.adaptadores.config;

import com.ram.catalogo.DatosModeloDePc;
import com.ram.catalogo.FichaDeModeloDePc;
import com.ram.catalogo.ModelosDePc;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/** Igual que CatalogoTransaccional: las transacciones van acá, no en la capa de aplicación. */
class ModelosDePcTransaccional implements ModelosDePc {

    private final ModelosDePc delegado;
    private final TransactionTemplate escritura;
    private final TransactionTemplate lectura;

    ModelosDePcTransaccional(ModelosDePc delegado, TransactionTemplate escritura, TransactionTemplate lectura) {
        this.delegado = delegado;
        this.escritura = escritura;
        this.lectura = lectura;
    }

    @Override
    public List<DatosModeloDePc> modelos() {
        return lectura.execute(e -> delegado.modelos());
    }

    @Override
    public void editar(String slug, FichaDeModeloDePc ficha) {
        escritura.executeWithoutResult(e -> delegado.editar(slug, ficha));
    }
}
