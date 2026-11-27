package com.ram.resenas.adaptadores.persistencia;

import com.ram.resenas.aplicacion.ResenasRepositorio;
import com.ram.resenas.dominio.Resena;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
class ResenasRepositorioJpa implements ResenasRepositorio {

    private final ResenaJpaRepository resenas;

    ResenasRepositorioJpa(ResenaJpaRepository resenas) {
        this.resenas = resenas;
    }

    @Override
    public List<Resena> todas() {
        return resenas.todas().stream().map(ResenasRepositorioJpa::aDominio).toList();
    }

    @Override
    public Optional<Resena> porId(UUID id) {
        return resenas.buscarPorId(id).map(ResenasRepositorioJpa::aDominio);
    }

    @Override
    public void guardar(Resena r) {
        ResenaJpaEntity entidad = resenas.buscarPorId(r.id()).orElseGet(() -> new ResenaJpaEntity(r.id(), r.creadaEn()));
        entidad.actualizar(r.autor(), r.estrellas(), r.texto(), r.fecha(), r.publicada());
        resenas.save(entidad);
    }

    @Override
    public void borrar(UUID id) {
        resenas.buscarPorId(id).ifPresent(resenas::delete);
    }

    private static Resena aDominio(ResenaJpaEntity e) {
        return new Resena(e.id(), e.autor(), e.estrellas(), e.texto(), e.fecha(), e.publicada(), e.creadaEn());
    }
}
