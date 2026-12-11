package com.ram.trafico.aplicacion;

import com.ram.trafico.CodigoQrNoEncontradoException;
import com.ram.trafico.DatosCodigoQr;
import com.ram.trafico.ResumenDeTrafico;
import com.ram.trafico.ResumenDeTrafico.Fila;
import com.ram.trafico.SinPermisoException;
import com.ram.trafico.TipoDeEvento;
import com.ram.trafico.Trafico;
import com.ram.trafico.dominio.CodigoQr;
import com.ram.trafico.dominio.EventoDeTrafico;
import com.ram.trafico.dominio.Validaciones;
import com.ram.usuarios.Rol;
import com.ram.usuarios.SesionActual;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** De dónde llega la gente y cuántos consultan por WhatsApp (ADR-021). Ver y configurar: solo el Dueño. */
public class ServicioTrafico implements Trafico {

    static final int DIAS_MAXIMOS = 366;

    private final TraficoRepositorio eventos;
    private final CodigosQrRepositorio codigos;
    private final SesionActual sesion;
    private final Clock reloj;
    private final ZoneId zona;

    public ServicioTrafico(TraficoRepositorio eventos, CodigosQrRepositorio codigos, SesionActual sesion, Clock reloj, ZoneId zona) {
        this.eventos = Objects.requireNonNull(eventos);
        this.codigos = Objects.requireNonNull(codigos);
        this.sesion = Objects.requireNonNull(sesion);
        this.reloj = Objects.requireNonNull(reloj);
        this.zona = Objects.requireNonNull(zona);
    }

    @Override
    public void registrar(TipoDeEvento tipo, String fuente, String pagina) {
        if (tipo == null || tipo == TipoDeEvento.ESCANEO_QR) {
            throw new IllegalArgumentException("Solo se registran visitas y clics de WhatsApp");
        }
        eventos.guardar(EventoDeTrafico.nuevo(tipo, fuente, pagina, reloj.instant()));
    }

    @Override
    public Optional<String> escanear(String codigo) {
        String limpio;
        try {
            limpio = Validaciones.codigo(codigo);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        return codigos.porCodigo(limpio).map(qr -> {
            Instant ahora = reloj.instant();
            String pagina = "/q/" + qr.codigo();
            eventos.guardar(EventoDeTrafico.nuevo(TipoDeEvento.ESCANEO_QR, qr.codigo(), pagina, ahora));
            // Un QR que abre WhatsApp directo: quien lo escanea cae en el chat, como si tocara el botón.
            // Sin esto, ese folleto aparecería con 0 % de conversión, justo al revés de lo que pasa.
            if (Validaciones.esWhatsApp(qr.destino())) {
                eventos.guardar(EventoDeTrafico.nuevo(TipoDeEvento.CLIC_WHATSAPP, qr.codigo(), pagina, ahora));
            }
            return qr.destino();
        });
    }

    @Override
    public Optional<String> destino(String codigo) {
        try {
            return codigos.porCodigo(Validaciones.codigo(codigo)).map(CodigoQr::destino);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    @Override
    public ResumenDeTrafico resumen(LocalDate desde, LocalDate hasta) {
        exigirDueno();
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new IllegalArgumentException("Revisá las fechas: la de inicio tiene que ser anterior a la de fin");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) >= DIAS_MAXIMOS) {
            throw new IllegalArgumentException("Elegí un rango de hasta un año");
        }
        Instant inicio = desde.atStartOfDay(zona).toInstant();
        Instant fin = hasta.plusDays(1).atStartOfDay(zona).toInstant();

        Map<String, long[]> porFuente = new LinkedHashMap<>();
        for (TraficoRepositorio.Conteo c : eventos.contar(inicio, fin)) {
            porFuente.computeIfAbsent(c.fuente(), f -> new long[3])[c.tipo().ordinal()] += c.cantidad();
        }
        List<Fila> filas = porFuente.entrySet().stream()
                .map(e -> new Fila(e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2]))
                .sorted(Comparator.comparingLong(Fila::llegadas).thenComparingLong(Fila::clicsWhatsapp).reversed()
                        .thenComparing(Fila::fuente))
                .toList();
        Fila total = new Fila("total",
                filas.stream().mapToLong(Fila::visitas).sum(),
                filas.stream().mapToLong(Fila::escaneos).sum(),
                filas.stream().mapToLong(Fila::clicsWhatsapp).sum());
        return new ResumenDeTrafico(filas, total);
    }

    @Override
    public List<DatosCodigoQr> codigos() {
        exigirDueno();
        return codigos.todos().stream().map(ServicioTrafico::aDatos).toList();
    }

    @Override
    public void crearCodigo(DatosCodigoQr datos) {
        exigirDueno();
        Objects.requireNonNull(datos, "Faltan los datos del código");
        CodigoQr nuevo = CodigoQr.nuevo(datos.codigo(), datos.descripcion(), datos.destino());
        if (codigos.porCodigo(nuevo.codigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe el código " + nuevo.codigo());
        }
        codigos.guardar(nuevo);
    }

    @Override
    public void editarCodigo(String codigo, String descripcion, String destino) {
        exigirDueno();
        CodigoQr qr = codigos.porCodigo(codigo == null ? "" : codigo.strip().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new CodigoQrNoEncontradoException(codigo));
        qr.editar(descripcion, destino);
        codigos.guardar(qr);
    }

    private void exigirDueno() {
        if (!sesion.requerido().tieneAlgunRol(Rol.DUENO)) {
            throw new SinPermisoException("Solo el dueño puede ver el tráfico y los códigos QR");
        }
    }

    private static DatosCodigoQr aDatos(CodigoQr qr) {
        return new DatosCodigoQr(qr.codigo(), qr.descripcion(), qr.destino());
    }
}
