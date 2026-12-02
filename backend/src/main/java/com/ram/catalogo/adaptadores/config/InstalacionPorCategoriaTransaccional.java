package com.ram.catalogo.adaptadores.config;

import com.ram.catalogo.Cuestionario;
import com.ram.catalogo.DatosInstalacion;
import com.ram.catalogo.InstalacionPorCategoria;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/** Igual que CatalogoTransaccional: las transacciones van acá, no en la capa de aplicación. */
class InstalacionPorCategoriaTransaccional implements InstalacionPorCategoria {

    private final InstalacionPorCategoria delegado;
    private final TransactionTemplate escritura;
    private final TransactionTemplate lectura;

    InstalacionPorCategoriaTransaccional(InstalacionPorCategoria delegado, TransactionTemplate escritura, TransactionTemplate lectura) {
        this.delegado = delegado;
        this.escritura = escritura;
        this.lectura = lectura;
    }

    @Override
    public List<DatosInstalacion> todas() {
        return lectura.execute(e -> delegado.todas());
    }

    @Override
    public void configurar(String categoria, Cuestionario cuestionario, Long desde) {
        escritura.executeWithoutResult(e -> delegado.configurar(categoria, cuestionario, desde));
    }
}
