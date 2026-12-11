package com.ram.trafico.adaptadores.persistencia;

import com.ram.trafico.aplicacion.CodigosQrRepositorio;
import com.ram.trafico.dominio.CodigoQr;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
class CodigosQrRepositorioJpa implements CodigosQrRepositorio {

    private final CodigoQrJpaRepository codigos;

    CodigosQrRepositorioJpa(CodigoQrJpaRepository codigos) {
        this.codigos = codigos;
    }

    @Override
    public List<CodigoQr> todos() {
        return codigos.todos().stream().map(CodigosQrRepositorioJpa::aDominio).toList();
    }

    @Override
    public Optional<CodigoQr> porCodigo(String codigo) {
        return codigos.buscarPorCodigo(codigo).map(CodigosQrRepositorioJpa::aDominio);
    }

    @Override
    public void guardar(CodigoQr qr) {
        CodigoQrJpaEntity entidad = codigos.buscarPorCodigo(qr.codigo())
                .orElseGet(() -> new CodigoQrJpaEntity(qr.id(), qr.codigo(), Instant.now()));
        entidad.actualizar(qr.descripcion(), qr.destino());
        codigos.save(entidad);
    }

    private static CodigoQr aDominio(CodigoQrJpaEntity e) {
        return new CodigoQr(e.id(), e.codigo(), e.descripcion(), e.destino());
    }
}
