package com.ram.catalogo.adaptadores.persistencia;

import com.ram.catalogo.ProductoId;
import com.ram.catalogo.TipoComponente;
import com.ram.catalogo.aplicacion.ModelosDePcRepositorio;
import com.ram.catalogo.dominio.ModeloDePc;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Implementa el puerto con JPA. Los modelos no se crean ni se borran desde la app: solo se editan (V17). */
@Component
class ModelosDePcRepositorioJpa implements ModelosDePcRepositorio {

    private final ModeloDePcJpaRepository modelos;

    ModelosDePcRepositorioJpa(ModeloDePcJpaRepository modelos) {
        this.modelos = modelos;
    }

    @Override
    public List<ModeloDePc> todos() {
        return modelos.todos().stream().map(ModelosDePcRepositorioJpa::aDominio).toList();
    }

    @Override
    public Optional<ModeloDePc> porSlug(String slug) {
        return modelos.buscarPorSlug(slug).map(ModelosDePcRepositorioJpa::aDominio);
    }

    @Override
    public void guardar(ModeloDePc m) {
        ModeloDePcJpaEntity entidad = modelos.buscarPorId(m.id())
                .orElseThrow(() -> new IllegalStateException("No existe el modelo " + m.slug()));
        Map<TipoComponente, ProductoId> p = m.piezas();
        entidad.actualizar(m.nombre(), m.descripcion(), id(p, TipoComponente.CPU), id(p, TipoComponente.MOTHER),
                id(p, TipoComponente.RAM), id(p, TipoComponente.GPU), id(p, TipoComponente.ALMACENAMIENTO),
                id(p, TipoComponente.FUENTE), id(p, TipoComponente.GABINETE));
        modelos.save(entidad);
    }

    private static UUID id(Map<TipoComponente, ProductoId> piezas, TipoComponente tipo) {
        ProductoId producto = piezas.get(tipo);
        return producto == null ? null : producto.valor();
    }

    private static ModeloDePc aDominio(ModeloDePcJpaEntity e) {
        Map<TipoComponente, ProductoId> piezas = new EnumMap<>(TipoComponente.class);
        poner(piezas, TipoComponente.CPU, e.cpu());
        poner(piezas, TipoComponente.MOTHER, e.mother());
        poner(piezas, TipoComponente.RAM, e.ram());
        poner(piezas, TipoComponente.GPU, e.gpu());
        poner(piezas, TipoComponente.ALMACENAMIENTO, e.almacenamiento());
        poner(piezas, TipoComponente.FUENTE, e.fuente());
        poner(piezas, TipoComponente.GABINETE, e.gabinete());
        return new ModeloDePc(e.id(), e.slug(), e.posicion(), e.nombre(), e.descripcion(), piezas);
    }

    private static void poner(Map<TipoComponente, ProductoId> piezas, TipoComponente tipo, UUID id) {
        if (id != null) {
            piezas.put(tipo, ProductoId.de(id));
        }
    }
}
