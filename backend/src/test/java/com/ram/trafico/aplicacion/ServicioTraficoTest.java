package com.ram.trafico.aplicacion;

import com.ram.trafico.CodigoQrNoEncontradoException;
import com.ram.trafico.DatosCodigoQr;
import com.ram.trafico.ResumenDeTrafico;
import com.ram.trafico.ResumenDeTrafico.Fila;
import com.ram.trafico.SinPermisoException;
import com.ram.trafico.TipoDeEvento;
import com.ram.trafico.dominio.CodigoQr;
import com.ram.trafico.dominio.EventoDeTrafico;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** La medición de tráfico (ADR-021). */
class ServicioTraficoTest {

    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");

    private final EventosEnMemoria eventos = new EventosEnMemoria();
    private final CodigosEnMemoria codigos = new CodigosEnMemoria();
    private UsuarioAutenticado logueado = usuario(Rol.DUENO);
    private Instant ahora = Instant.parse("2026-12-02T15:00:00Z");
    private ServicioTrafico servicio;

    @BeforeEach
    void preparar() {
        Clock reloj = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zona) {
                return this;
            }

            @Override
            public Instant instant() {
                return ahora;
            }
        };
        servicio = new ServicioTrafico(eventos, codigos, () -> Optional.ofNullable(logueado), reloj, ARGENTINA);
        codigos.guardar(CodigoQr.nuevo("sticker", "Sticker", "/servicios"));
    }

    @Test
    void registraVisitasYClics_conLaFuenteYLaPaginaLimpias() {
        logueado = null; // la tienda: nadie logueado
        servicio.registrar(TipoDeEvento.VISITA, " Google ", "/productos/kit?utm_source=x#arriba");

        EventoDeTrafico e = eventos.guardados.getFirst();
        assertThat(e.fuente()).isEqualTo("google");
        assertThat(e.pagina()).isEqualTo("/productos/kit");
    }

    @Test
    void noAceptaEscaneosPorElEndpointDeEventos_niDatosRaros() {
        assertThatThrownBy(() -> servicio.registrar(TipoDeEvento.ESCANEO_QR, "sticker", "/")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> servicio.registrar(null, "google", "/")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> servicio.registrar(TipoDeEvento.VISITA, "<script>", "/")).hasMessageContaining("fuente");
        assertThatThrownBy(() -> servicio.registrar(TipoDeEvento.VISITA, "x".repeat(41), "/")).hasMessageContaining("fuente");
        assertThatThrownBy(() -> servicio.registrar(TipoDeEvento.VISITA, "google", "https://otro.com/")).hasMessageContaining("página");
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    void elEscaneoCuentaConElCodigoComoFuente_yDevuelveElDestino() {
        assertThat(servicio.escanear("STICKER")).contains("/servicios");

        EventoDeTrafico e = eventos.guardados.getFirst();
        assertThat(e.tipo()).isEqualTo(TipoDeEvento.ESCANEO_QR);
        assertThat(e.fuente()).isEqualTo("sticker");
    }

    @Test
    void unCodigoQueNoExiste_noCuentaNada() {
        assertThat(servicio.escanear("no-existe")).isEmpty();
        assertThat(servicio.escanear("../../etc")).isEmpty();
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    void elDestinoSinContar_paraBotsOElLimite() {
        assertThat(servicio.destino("sticker")).contains("/servicios");
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    void elResumenSumaPorFuente_ordenaPorLlegadas_yCalculaLaConversion() {
        // 2 de diciembre, en Argentina
        servicio.registrar(TipoDeEvento.VISITA, "google", "/");
        servicio.registrar(TipoDeEvento.VISITA, "google", "/servicios");
        servicio.registrar(TipoDeEvento.VISITA, "google", "/");
        servicio.registrar(TipoDeEvento.CLIC_WHATSAPP, "google", "/");
        servicio.escanear("sticker");
        servicio.registrar(TipoDeEvento.CLIC_WHATSAPP, "sticker", "/servicios");
        servicio.registrar(TipoDeEvento.VISITA, "instagram", "/");

        ResumenDeTrafico r = servicio.resumen(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 2));

        assertThat(r.fuentes()).extracting(Fila::fuente).containsExactly("google", "sticker", "instagram"); // empate en llegadas: primero el que más convierte
        Fila google = r.fuentes().getFirst();
        assertThat(google.visitas()).isEqualTo(3L);
        assertThat(google.clicsWhatsapp()).isEqualTo(1L);
        assertThat(google.conversion()).isEqualTo(33.3);
        Fila sticker = r.fuentes().get(1);
        assertThat(sticker.escaneos()).isEqualTo(1L);
        assertThat(sticker.conversion()).isEqualTo(100.0);
        assertThat(r.total().llegadas()).isEqualTo(5L);
        assertThat(r.total().clicsWhatsapp()).isEqualTo(2L);
        assertThat(r.total().conversion()).isEqualTo(40.0);
    }

    @Test
    void losDiasSonDeArgentina() {
        // 3 de diciembre a la 01:30 UTC = 2 de diciembre a las 22:30 en Argentina
        ahora = Instant.parse("2026-12-03T01:30:00Z");
        servicio.registrar(TipoDeEvento.VISITA, "google", "/");

        assertThat(servicio.resumen(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 2)).total().visitas()).isEqualTo(1L);
        assertThat(servicio.resumen(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 3)).total().visitas()).isEqualTo(0L);
    }

    @Test
    void sinLlegadasLaConversionEsCero_yLasFechasSeValidan() {
        assertThat(servicio.resumen(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)).total().conversion()).isEqualTo(0.0);
        assertThatThrownBy(() -> servicio.resumen(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1))).hasMessageContaining("fechas");
        assertThatThrownBy(() -> servicio.resumen(LocalDate.of(2024, 1, 1), LocalDate.of(2026, 1, 1))).hasMessageContaining("año");
    }

    @Test
    void elDuenoCreaYEditaCodigos_peroNoCambiaElCodigoNiApuntaAOtroSitio() {
        servicio.crearCodigo(new DatosCodigoQr(" Folleto-Verano ", "Folleto de verano", "/productos?categoria=camaras"));
        servicio.editarCodigo("folleto-verano", "Folleto 2027", "/arma-tu-pc");

        assertThat(servicio.codigos()).extracting(DatosCodigoQr::codigo).containsExactly("folleto-verano", "sticker");
        assertThat(servicio.codigos().getFirst().destino()).isEqualTo("/arma-tu-pc");

        assertThatThrownBy(() -> servicio.crearCodigo(new DatosCodigoQr("sticker", "", "/"))).hasMessageContaining("Ya existe");
        assertThatThrownBy(() -> servicio.crearCodigo(new DatosCodigoQr("con espacio", "", "/"))).hasMessageContaining("código");
        assertThatThrownBy(() -> servicio.editarCodigo("sticker", "", "https://otro.com")).hasMessageContaining("destino");
        assertThatThrownBy(() -> servicio.editarCodigo("sticker", "", "http://wa.me/549341")).hasMessageContaining("destino");
        assertThatThrownBy(() -> servicio.editarCodigo("sticker", "", "https://wa.me.trucho.com/549341")).hasMessageContaining("destino");
        assertThatThrownBy(() -> servicio.editarCodigo("sticker", "", "https://usuario@wa.me/549341")).hasMessageContaining("destino");
        assertThatThrownBy(() -> servicio.editarCodigo("sticker", "", "https://wa.me/549341?text=con espacios")).hasMessageContaining("destino");
        assertThatThrownBy(() -> servicio.editarCodigo("sticker", "", "//otro.com")).hasMessageContaining("destino");
        assertThatThrownBy(() -> servicio.editarCodigo("sticker", "", "/\\otro.com")).hasMessageContaining("destino");
        assertThatThrownBy(() -> servicio.editarCodigo("no-existe", "", "/")).isInstanceOf(CodigoQrNoEncontradoException.class);
        assertThat(servicio.destino("sticker")).contains("/servicios");
    }

    @Test
    void unQrPuedeAbrirWhatsAppDirecto_yCuentaComoEscaneoYComoClic() {
        String chat = "https://wa.me/5493417847613?text=%C2%A1Hola!%20Vi%20el%20folleto";
        servicio.crearCodigo(new DatosCodigoQr("blanco", "Folleto B/N", chat));
        servicio.crearCodigo(new DatosCodigoQr("api", "", "https://api.whatsapp.com/send?phone=5493417847613"));

        assertThat(servicio.escanear("blanco")).contains(chat);

        assertThat(eventos.guardados).extracting(EventoDeTrafico::tipo).containsExactly(TipoDeEvento.ESCANEO_QR, TipoDeEvento.CLIC_WHATSAPP);
        assertThat(eventos.guardados).extracting(EventoDeTrafico::fuente).containsExactly("blanco", "blanco");
        Fila blanco = servicio.resumen(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 2)).fuentes().getFirst();
        assertThat(blanco.conversion()).isEqualTo(100.0);
    }

    @Test
    void soloElDuenoVeElTraficoYLosCodigos() {
        logueado = usuario(Rol.TECNICO);
        assertThatThrownBy(() -> servicio.resumen(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2))).isInstanceOf(SinPermisoException.class);
        assertThatThrownBy(() -> servicio.codigos()).isInstanceOf(SinPermisoException.class);
        assertThatThrownBy(() -> servicio.crearCodigo(new DatosCodigoQr("x", "", "/"))).isInstanceOf(SinPermisoException.class);
    }

    private static UsuarioAutenticado usuario(Rol rol) {
        return new UsuarioAutenticado(UUID.randomUUID(), UUID.randomUUID(), "X", TipoDeCuenta.PERSONAL, rol);
    }

    /** Hace el mismo "group by" que la base. */
    static final class EventosEnMemoria implements TraficoRepositorio {
        final List<EventoDeTrafico> guardados = new ArrayList<>();

        @Override
        public void guardar(EventoDeTrafico evento) {
            guardados.add(evento);
        }

        @Override
        public List<Conteo> contar(Instant desde, Instant hasta) {
            Map<String, Long> cuenta = new LinkedHashMap<>();
            guardados.stream()
                    .filter(e -> !e.ocurridoEn().isBefore(desde) && e.ocurridoEn().isBefore(hasta))
                    .forEach(e -> cuenta.merge(e.fuente() + "|" + e.tipo(), 1L, Long::sum));
            return cuenta.entrySet().stream()
                    .map(c -> new Conteo(c.getKey().split("\\|")[0], TipoDeEvento.valueOf(c.getKey().split("\\|")[1]), c.getValue()))
                    .toList();
        }
    }

    static final class CodigosEnMemoria implements CodigosQrRepositorio {
        private final List<CodigoQr> codigos = new ArrayList<>();

        @Override
        public List<CodigoQr> todos() {
            return codigos.stream().sorted(Comparator.comparing(CodigoQr::codigo)).toList();
        }

        @Override
        public Optional<CodigoQr> porCodigo(String codigo) {
            return codigos.stream().filter(c -> c.codigo().equals(codigo)).findFirst();
        }

        @Override
        public void guardar(CodigoQr codigo) {
            if (!codigos.contains(codigo)) {
                codigos.add(codigo);
            }
        }
    }
}
