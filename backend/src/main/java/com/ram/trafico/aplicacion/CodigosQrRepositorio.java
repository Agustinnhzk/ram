package com.ram.trafico.aplicacion;

import com.ram.trafico.dominio.CodigoQr;

import java.util.List;
import java.util.Optional;

/** Puerto de salida: los códigos QR del taller actual. */
public interface CodigosQrRepositorio {

    /** Ordenados por código. */
    List<CodigoQr> todos();

    Optional<CodigoQr> porCodigo(String codigo);

    void guardar(CodigoQr codigo);
}
