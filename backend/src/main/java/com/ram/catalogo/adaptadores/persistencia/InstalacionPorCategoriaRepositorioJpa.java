package com.ram.catalogo.adaptadores.persistencia;

import com.ram.catalogo.aplicacion.InstalacionPorCategoriaRepositorio;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
class InstalacionPorCategoriaRepositorioJpa implements InstalacionPorCategoriaRepositorio {

    private final InstalacionPorCategoriaJpaRepository instalaciones;

    InstalacionPorCategoriaRepositorioJpa(InstalacionPorCategoriaJpaRepository instalaciones) {
        this.instalaciones = instalaciones;
    }

    @Override
    public Map<UUID, Configuracion> todas() {
        return instalaciones.todas().stream().collect(Collectors.toMap(
                InstalacionPorCategoriaJpaEntity::categoriaId, e -> new Configuracion(e.cuestionario(), e.desde())));
    }

    @Override
    public void guardar(UUID categoriaId, Configuracion configuracion) {
        InstalacionPorCategoriaJpaEntity entidad = instalaciones.buscarPorCategoria(categoriaId)
                .orElseGet(() -> new InstalacionPorCategoriaJpaEntity(categoriaId));
        entidad.actualizar(configuracion.cuestionario(), configuracion.desde());
        instalaciones.save(entidad);
    }
}
