package com.ram.catalogo.aplicacion;

import com.ram.catalogo.Cuestionario;
import com.ram.catalogo.DatosInstalacion;
import com.ram.catalogo.InstalacionPorCategoria;
import com.ram.catalogo.SinPermisoException;
import com.ram.catalogo.aplicacion.InstalacionPorCategoriaRepositorio.Configuracion;
import com.ram.catalogo.dominio.Categoria;
import com.ram.usuarios.Rol;
import com.ram.usuarios.SesionActual;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Cómo se cotiza la instalación de cada categoría (ADR-020). Configurarla: solo el Dueño. */
public class ServicioInstalacionPorCategoria implements InstalacionPorCategoria {

    /** Un precio de referencia más alto que esto es casi seguro un cero de más. */
    static final long DESDE_MAXIMO = 100_000_000L;

    private static final Configuracion SIN_CONFIGURAR = new Configuracion(Cuestionario.GENERAL, null);

    private final ProductosRepositorio productos;
    private final InstalacionPorCategoriaRepositorio instalaciones;
    private final SesionActual sesion;

    public ServicioInstalacionPorCategoria(ProductosRepositorio productos, InstalacionPorCategoriaRepositorio instalaciones,
                                           SesionActual sesion) {
        this.productos = Objects.requireNonNull(productos);
        this.instalaciones = Objects.requireNonNull(instalaciones);
        this.sesion = Objects.requireNonNull(sesion);
    }

    @Override
    public List<DatosInstalacion> todas() {
        Map<UUID, Configuracion> configuradas = instalaciones.todas();
        return productos.categorias().stream()
                .filter(Categoria::conInstalacion)
                .map(c -> {
                    Configuracion conf = configuradas.getOrDefault(c.id(), SIN_CONFIGURAR);
                    return new DatosInstalacion(c.slug(), c.nombre(), conf.cuestionario(), conf.desde());
                })
                .toList();
    }

    @Override
    public void configurar(String categoria, Cuestionario cuestionario, Long desde) {
        if (!sesion.requerido().tieneAlgunRol(Rol.DUENO)) {
            throw new SinPermisoException("Solo el dueño puede cambiar cómo se cotizan las instalaciones");
        }
        Categoria c = productos.categoriaPorSlug(categoria)
                .orElseThrow(() -> new IllegalArgumentException("No existe la categoría " + categoria));
        if (!c.conInstalacion()) {
            throw new IllegalArgumentException("La categoría " + c.nombre() + " no se instala a domicilio");
        }
        if (cuestionario == null) {
            throw new IllegalArgumentException("Elegí qué preguntas se le hacen al cliente");
        }
        if (desde != null && (desde < 0 || desde > DESDE_MAXIMO)) {
            throw new IllegalArgumentException("Revisá el precio de referencia");
        }
        instalaciones.guardar(c.id(), new Configuracion(cuestionario, desde));
    }
}
