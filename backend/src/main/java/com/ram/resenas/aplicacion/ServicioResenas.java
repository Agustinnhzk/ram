package com.ram.resenas.aplicacion;

import com.ram.resenas.DatosResena;
import com.ram.resenas.ResenaNoEncontradaException;
import com.ram.resenas.ResenaNueva;
import com.ram.resenas.Resenas;
import com.ram.resenas.SinPermisoException;
import com.ram.resenas.dominio.Resena;
import com.ram.usuarios.Rol;
import com.ram.usuarios.SesionActual;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Las reseñas que se muestran en el inicio (ADR-019). Cargar, editar y borrar: solo el Dueño. */
public class ServicioResenas implements Resenas {

    private final ResenasRepositorio resenas;
    private final SesionActual sesion;
    private final Clock reloj;
    private final ZoneId zona;

    public ServicioResenas(ResenasRepositorio resenas, SesionActual sesion, Clock reloj, ZoneId zona) {
        this.resenas = Objects.requireNonNull(resenas);
        this.sesion = Objects.requireNonNull(sesion);
        this.reloj = Objects.requireNonNull(reloj);
        this.zona = Objects.requireNonNull(zona);
    }

    @Override
    public List<DatosResena> publicadas() {
        return resenas.todas().stream().filter(Resena::publicada).map(ServicioResenas::aDatos).toList();
    }

    @Override
    public List<DatosResena> todas() {
        return resenas.todas().stream().map(ServicioResenas::aDatos).toList();
    }

    @Override
    public UUID crear(ResenaNueva datos) {
        exigirDueno();
        Resena nueva = Resena.nueva(datos, hoy(), reloj.instant());
        resenas.guardar(nueva);
        return nueva.id();
    }

    @Override
    public void editar(UUID id, ResenaNueva datos) {
        exigirDueno();
        Resena resena = buscar(id);
        resena.editar(datos, hoy());
        resenas.guardar(resena);
    }

    @Override
    public void borrar(UUID id) {
        exigirDueno();
        buscar(id);
        resenas.borrar(id);
    }

    private Resena buscar(UUID id) {
        return resenas.porId(id).orElseThrow(() -> new ResenaNoEncontradaException(String.valueOf(id)));
    }

    private void exigirDueno() {
        if (!sesion.requerido().tieneAlgunRol(Rol.DUENO)) {
            throw new SinPermisoException("Solo el dueño puede cargar y publicar reseñas");
        }
    }

    private LocalDate hoy() {
        return LocalDate.ofInstant(reloj.instant(), zona);
    }

    private static DatosResena aDatos(Resena r) {
        return new DatosResena(r.id(), r.autor(), r.estrellas(), r.texto(), r.fecha(), r.publicada());
    }
}
