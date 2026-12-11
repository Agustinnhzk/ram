package com.ram.proyectos.adaptadores.config;

import com.ram.archivos.ArchivoSubido;
import com.ram.proyectos.DatosProyecto;
import com.ram.proyectos.ProyectoNuevo;
import com.ram.proyectos.Proyectos;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

class ProyectosTransaccional implements Proyectos {

    private final Proyectos delegado;
    private final TransactionTemplate escritura;
    private final TransactionTemplate lectura;

    ProyectosTransaccional(Proyectos delegado, TransactionTemplate escritura, TransactionTemplate lectura) {
        this.delegado = delegado;
        this.escritura = escritura;
        this.lectura = lectura;
    }

    @Override
    public List<DatosProyecto> publicados() {
        return lectura.execute(e -> delegado.publicados());
    }

    @Override
    public Optional<DatosProyecto> publicado(String slug) {
        return lectura.execute(e -> delegado.publicado(slug));
    }

    @Override
    public Optional<byte[]> fotoPublica(UUID foto, boolean chica) {
        return lectura.execute(e -> delegado.fotoPublica(foto, chica));
    }

    @Override
    public List<DatosProyecto> todos() {
        return lectura.execute(e -> delegado.todos());
    }

    @Override
    public Optional<DatosProyecto> obtener(UUID id) {
        return lectura.execute(e -> delegado.obtener(id));
    }

    @Override
    public UUID crear(ProyectoNuevo datos) {
        return escritura.execute(e -> delegado.crear(datos));
    }

    @Override
    public void editar(UUID id, ProyectoNuevo datos) {
        escritura.executeWithoutResult(e -> delegado.editar(id, datos));
    }

    @Override
    public void borrar(UUID id) {
        escritura.executeWithoutResult(e -> delegado.borrar(id));
    }

    @Override
    public UUID agregarFoto(UUID proyecto, ArchivoSubido imagen) {
        return escritura.execute(e -> delegado.agregarFoto(proyecto, imagen));
    }

    @Override
    public void borrarFoto(UUID proyecto, UUID foto) {
        escritura.executeWithoutResult(e -> delegado.borrarFoto(proyecto, foto));
    }

    @Override
    public void ordenarFotos(UUID proyecto, List<UUID> orden) {
        escritura.executeWithoutResult(e -> delegado.ordenarFotos(proyecto, orden));
    }

    @Override
    public Optional<byte[]> foto(UUID foto, boolean chica) {
        return lectura.execute(e -> delegado.foto(foto, chica));
    }
}
