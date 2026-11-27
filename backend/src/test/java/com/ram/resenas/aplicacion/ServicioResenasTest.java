package com.ram.resenas.aplicacion;

import com.ram.resenas.DatosResena;
import com.ram.resenas.ResenaNoEncontradaException;
import com.ram.resenas.ResenaNueva;
import com.ram.resenas.SinPermisoException;
import com.ram.resenas.dominio.Resena;
import com.ram.usuarios.Rol;
import com.ram.usuarios.TipoDeCuenta;
import com.ram.usuarios.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Las reseñas que se muestran en el inicio (ADR-019). */
class ServicioResenasTest {

    /** 26/11/2026 a las 23:30 de Argentina = 27/11 02:30 UTC: "hoy" tiene que ser el 26. */
    private static final Instant AHORA = Instant.parse("2026-11-27T02:30:00Z");
    private static final LocalDate HOY = LocalDate.of(2026, 11, 26);

    private final ResenasEnMemoria memoria = new ResenasEnMemoria();
    private UsuarioAutenticado logueado = usuario(Rol.DUENO);
    private ServicioResenas servicio;

    @BeforeEach
    void preparar() {
        servicio = new ServicioResenas(memoria, () -> Optional.ofNullable(logueado), Clock.fixed(AHORA, ZoneOffset.UTC),
                ZoneId.of("America/Argentina/Buenos_Aires"));
    }

    @Test
    void laTiendaVeSoloLasPublicadas_deLaMasNuevaALaMasVieja() {
        UUID vieja = servicio.crear(new ResenaNueva("Laura G.", 5, "Excelente atención", HOY.minusDays(30), true));
        servicio.crear(new ResenaNueva("Sin publicar", 3, "Bien", HOY.minusDays(1), false));
        UUID nueva = servicio.crear(new ResenaNueva("Marcos P.", 4, "Rápidos y claros", HOY.minusDays(2), true));

        assertThat(servicio.publicadas()).extracting(DatosResena::id).containsExactly(nueva, vieja);
        assertThat(servicio.todas()).hasSize(3);
    }

    @Test
    void sinFechaEsHoy_enLaHoraDeArgentina() {
        servicio.crear(new ResenaNueva("  Laura G. ", 5, " Excelente ", null, true));

        DatosResena r = servicio.todas().getFirst();
        assertThat(r.fecha()).isEqualTo(HOY);
        assertThat(r.autor()).isEqualTo("Laura G.");
        assertThat(r.texto()).isEqualTo("Excelente");
    }

    @Test
    void validaLasEstrellasElTextoYLaFecha() {
        assertThatThrownBy(() -> servicio.crear(new ResenaNueva("A", 0, "Texto", HOY, true))).hasMessageContaining("1 a 5");
        assertThatThrownBy(() -> servicio.crear(new ResenaNueva("A", 6, "Texto", HOY, true))).hasMessageContaining("1 a 5");
        assertThatThrownBy(() -> servicio.crear(new ResenaNueva(" ", 5, "Texto", HOY, true))).hasMessageContaining("nombre");
        assertThatThrownBy(() -> servicio.crear(new ResenaNueva("A", 5, "", HOY, true))).hasMessageContaining("texto");
        assertThatThrownBy(() -> servicio.crear(new ResenaNueva("A", 5, "Texto", HOY.plusDays(1), true))).hasMessageContaining("futura");
        assertThatThrownBy(() -> servicio.crear(new ResenaNueva("A", 5, "x".repeat(1001), HOY, true))).hasMessageContaining("1000");
        assertThat(servicio.todas()).isEmpty();
    }

    @Test
    void seEditaYSeBorra() {
        UUID id = servicio.crear(new ResenaNueva("Laura G.", 5, "Excelente", HOY, true));
        servicio.editar(id, new ResenaNueva("Laura G.", 4, "Muy buena", HOY, false));

        assertThat(servicio.publicadas()).isEmpty();
        assertThat(servicio.todas().getFirst().estrellas()).isEqualTo(4);

        servicio.borrar(id);
        assertThat(servicio.todas()).isEmpty();
        assertThatThrownBy(() -> servicio.borrar(id)).isInstanceOf(ResenaNoEncontradaException.class);
    }

    @Test
    void soloElDuenoLasCarga_peroCualquieraLasVe() {
        servicio.crear(new ResenaNueva("Laura G.", 5, "Excelente", HOY, true));
        logueado = usuario(Rol.MOSTRADOR);

        assertThatThrownBy(() -> servicio.crear(new ResenaNueva("X", 5, "Y", HOY, true))).isInstanceOf(SinPermisoException.class);
        logueado = null;
        assertThat(servicio.publicadas()).hasSize(1);
    }

    private static UsuarioAutenticado usuario(Rol rol) {
        return new UsuarioAutenticado(UUID.randomUUID(), UUID.randomUUID(), "X", TipoDeCuenta.PERSONAL, rol);
    }

    /** Como la base: de la más nueva a la más vieja, y con la misma fecha, la última cargada primero. */
    static final class ResenasEnMemoria implements ResenasRepositorio {

        private final List<Resena> resenas = new ArrayList<>();

        @Override
        public List<Resena> todas() {
            return resenas.stream()
                    .sorted(Comparator.comparing(Resena::fecha).thenComparing(Resena::creadaEn).reversed())
                    .toList();
        }

        @Override
        public Optional<Resena> porId(UUID id) {
            return resenas.stream().filter(r -> r.id().equals(id)).findFirst();
        }

        @Override
        public void guardar(Resena resena) {
            if (!resenas.contains(resena)) {
                resenas.add(resena);
            }
        }

        @Override
        public void borrar(UUID id) {
            resenas.removeIf(r -> r.id().equals(id));
        }
    }
}
