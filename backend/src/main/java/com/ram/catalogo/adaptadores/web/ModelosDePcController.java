package com.ram.catalogo.adaptadores.web;

import com.ram.catalogo.DatosModeloDePc;
import com.ram.catalogo.FichaDeModeloDePc;
import com.ram.catalogo.ModelosDePc;
import com.ram.catalogo.ProductoId;
import com.ram.catalogo.TipoComponente;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * Las PC prearmadas de Armá tu PC (ADR-019).
 *
 * <pre>
 * GET /api/publico/modelos-de-pc          para la tienda: piezas por slug (forma de "ModeloDePc" en web/src/lib/api/tipos.ts)
 * GET /api/sistema/modelos-de-pc          para el sistema: piezas por id de producto
 * PUT /api/sistema/modelos-de-pc/{slug}   {"nombre", "descripcion", "piezas": {"cpu": id, "gpu": null, ...}}
 * </pre>
 *
 * <p>En los dos GET, una pieza vacía no viene. Sin "gpu", la PC usa los gráficos del procesador.
 */
@RestController
class ModelosDePcController {

    private final ModelosDePc modelos;

    ModelosDePcController(ModelosDePc modelos) {
        this.modelos = modelos;
    }

    @GetMapping("/api/publico/modelos-de-pc")
    List<ModeloJson> publicos() {
        return modelos.modelos().stream().map(m -> ModeloJson.de(m, DatosModeloDePc.PiezaDeModelo::slug)).toList();
    }

    @GetMapping("/api/sistema/modelos-de-pc")
    List<ModeloJson> delSistema() {
        return modelos.modelos().stream().map(m -> ModeloJson.de(m, p -> p.producto().toString())).toList();
    }

    @PutMapping("/api/sistema/modelos-de-pc/{slug}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void editar(@PathVariable String slug, @RequestBody FichaJson ficha) {
        modelos.editar(slug, ficha.aDominio());
    }

    /** @param componentes tipo en minúsculas ("cpu", "almacenamiento") → slug o id, según quién lo pide */
    record ModeloJson(String slug, String nombre, String descripcion, Map<String, String> componentes) {
        static ModeloJson de(DatosModeloDePc m, Function<DatosModeloDePc.PiezaDeModelo, String> valor) {
            Map<String, String> componentes = new LinkedHashMap<>();
            m.piezas().forEach(p -> componentes.put(p.tipo().name().toLowerCase(Locale.ROOT), valor.apply(p)));
            return new ModeloJson(m.slug(), m.nombre(), m.descripcion(), componentes);
        }
    }

    /** @param piezas tipo en minúsculas → id del producto, o null para dejarla vacía */
    record FichaJson(String nombre, String descripcion, Map<String, UUID> piezas) {
        FichaDeModeloDePc aDominio() {
            Map<TipoComponente, ProductoId> elegidas = new EnumMap<>(TipoComponente.class);
            if (piezas != null) {
                piezas.forEach((tipo, id) -> {
                    TipoComponente t = tipoDe(tipo);
                    if (id != null) {
                        elegidas.put(t, ProductoId.de(id));
                    }
                });
            }
            return new FichaDeModeloDePc(nombre, descripcion, elegidas);
        }

        private static TipoComponente tipoDe(String texto) {
            try {
                return TipoComponente.valueOf(texto.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new IllegalArgumentException("No existe el tipo de pieza \"" + texto + "\"");
            }
        }
    }
}
