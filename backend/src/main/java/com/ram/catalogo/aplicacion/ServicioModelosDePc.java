package com.ram.catalogo.aplicacion;

import com.ram.catalogo.Catalogo;
import com.ram.catalogo.DatosModeloDePc;
import com.ram.catalogo.DatosModeloDePc.PiezaDeModelo;
import com.ram.catalogo.DatosProducto;
import com.ram.catalogo.FichaDeModeloDePc;
import com.ram.catalogo.ModeloDePcNoEncontradoException;
import com.ram.catalogo.ModelosDePc;
import com.ram.catalogo.ProductoId;
import com.ram.catalogo.SinPermisoException;
import com.ram.catalogo.TipoComponente;
import com.ram.catalogo.dominio.ModeloDePc;
import com.ram.usuarios.Rol;
import com.ram.usuarios.SesionActual;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Las PC prearmadas de Armá tu PC (ADR-019). Editarlas: solo el Dueño. */
public class ServicioModelosDePc implements ModelosDePc {

    private final ModelosDePcRepositorio modelos;
    private final Catalogo catalogo;
    private final SesionActual sesion;

    public ServicioModelosDePc(ModelosDePcRepositorio modelos, Catalogo catalogo, SesionActual sesion) {
        this.modelos = Objects.requireNonNull(modelos);
        this.catalogo = Objects.requireNonNull(catalogo);
        this.sesion = Objects.requireNonNull(sesion);
    }

    @Override
    public List<DatosModeloDePc> modelos() {
        Map<ProductoId, DatosProducto> componentes = componentesPorId();
        return modelos.todos().stream().map(m -> aDatos(m, componentes)).toList();
    }

    @Override
    public void editar(String slug, FichaDeModeloDePc ficha) {
        if (!sesion.requerido().tieneAlgunRol(Rol.DUENO)) {
            throw new SinPermisoException("Solo el dueño puede cambiar las PC prearmadas");
        }
        ModeloDePc modelo = modelos.porSlug(slug).orElseThrow(() -> new ModeloDePcNoEncontradoException(slug));
        Objects.requireNonNull(ficha, "Faltan los datos del modelo");

        Map<ProductoId, DatosProducto> componentes = componentesPorId();
        if (ficha.piezas() != null) {
            ficha.piezas().forEach((tipo, producto) -> {
                if (producto == null) {
                    return;
                }
                DatosProducto elegido = componentes.get(producto);
                if (elegido == null || elegido.tecnicos().tipo() != tipo) {
                    throw new IllegalArgumentException("El producto elegido para " + nombreDe(tipo) + " no es un componente de ese tipo");
                }
            });
        }
        modelo.editar(ficha.nombre(), ficha.descripcion(), ficha.piezas());
        modelos.guardar(modelo);
    }

    private Map<ProductoId, DatosProducto> componentesPorId() {
        return catalogo.componentes().stream().collect(Collectors.toMap(DatosProducto::id, Function.identity()));
    }

    /** Solo las piezas que siguen siendo componentes de ese tipo: si un producto cambió, la pieza queda vacía. */
    private static DatosModeloDePc aDatos(ModeloDePc m, Map<ProductoId, DatosProducto> componentes) {
        List<PiezaDeModelo> piezas = new ArrayList<>();
        m.piezas().forEach((tipo, producto) -> {
            DatosProducto p = componentes.get(producto);
            if (p != null && p.tecnicos().tipo() == tipo) {
                piezas.add(new PiezaDeModelo(tipo, producto, p.slug(), p.nombre()));
            }
        });
        return new DatosModeloDePc(m.slug(), m.nombre(), m.descripcion(), List.copyOf(piezas));
    }

    private static String nombreDe(TipoComponente tipo) {
        return switch (tipo) {
            case CPU -> "el procesador";
            case MOTHER -> "la mother";
            case RAM -> "la memoria";
            case GPU -> "la placa de video";
            case ALMACENAMIENTO -> "el almacenamiento";
            case FUENTE -> "la fuente";
            case GABINETE -> "el gabinete";
        };
    }
}
