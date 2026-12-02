package com.ram.catalogo.adaptadores.web;

import com.ram.catalogo.Cuestionario;
import com.ram.catalogo.DatosInstalacion;
import com.ram.catalogo.InstalacionPorCategoria;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * "Quiero la instalación" (ADR-020).
 *
 * <pre>
 * GET /api/publico/instalacion-por-categoria          [{"categoria", "nombreCategoria", "cuestionario", "desde"}]
 * GET /api/sistema/instalacion-por-categoria          lo mismo, para la pantalla de Precios
 * PUT /api/sistema/instalacion-por-categoria/{slug}   {"cuestionario": "CAMARAS", "desde": 45000 | null}
 * </pre>
 */
@RestController
class InstalacionPorCategoriaController {

    private final InstalacionPorCategoria instalaciones;

    InstalacionPorCategoriaController(InstalacionPorCategoria instalaciones) {
        this.instalaciones = instalaciones;
    }

    @GetMapping({"/api/publico/instalacion-por-categoria", "/api/sistema/instalacion-por-categoria"})
    List<DatosInstalacion> todas() {
        return instalaciones.todas();
    }

    @PutMapping("/api/sistema/instalacion-por-categoria/{categoria}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void configurar(@PathVariable String categoria, @RequestBody ConfiguracionJson datos) {
        instalaciones.configurar(categoria, datos.cuestionario(), datos.desde());
    }

    record ConfiguracionJson(Cuestionario cuestionario, Long desde) {
    }
}
