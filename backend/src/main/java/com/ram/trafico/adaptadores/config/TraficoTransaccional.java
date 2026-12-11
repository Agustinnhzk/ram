package com.ram.trafico.adaptadores.config;

import com.ram.trafico.DatosCodigoQr;
import com.ram.trafico.ResumenDeTrafico;
import com.ram.trafico.TipoDeEvento;
import com.ram.trafico.Trafico;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

class TraficoTransaccional implements Trafico {

    private final Trafico delegado;
    private final TransactionTemplate escritura;
    private final TransactionTemplate lectura;

    TraficoTransaccional(Trafico delegado, TransactionTemplate escritura, TransactionTemplate lectura) {
        this.delegado = delegado;
        this.escritura = escritura;
        this.lectura = lectura;
    }

    @Override
    public void registrar(TipoDeEvento tipo, String fuente, String pagina) {
        escritura.executeWithoutResult(e -> delegado.registrar(tipo, fuente, pagina));
    }

    @Override
    public Optional<String> escanear(String codigo) {
        return escritura.execute(e -> delegado.escanear(codigo));
    }

    @Override
    public Optional<String> destino(String codigo) {
        return lectura.execute(e -> delegado.destino(codigo));
    }

    @Override
    public ResumenDeTrafico resumen(LocalDate desde, LocalDate hasta) {
        return lectura.execute(e -> delegado.resumen(desde, hasta));
    }

    @Override
    public List<DatosCodigoQr> codigos() {
        return lectura.execute(e -> delegado.codigos());
    }

    @Override
    public void crearCodigo(DatosCodigoQr codigo) {
        escritura.executeWithoutResult(e -> delegado.crearCodigo(codigo));
    }

    @Override
    public void editarCodigo(String codigo, String descripcion, String destino) {
        escritura.executeWithoutResult(e -> delegado.editarCodigo(codigo, descripcion, destino));
    }
}
