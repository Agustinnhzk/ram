package com.ram.proyectos.aplicacion;

import com.ram.archivos.ArchivoSubido;
import com.ram.archivos.ImagenLista;
import com.ram.archivos.TipoDeArchivo;
import com.ram.proyectos.DatosProyecto;
import com.ram.proyectos.ProyectoNuevo;
import com.ram.proyectos.SinPermisoException;
import com.ram.proyectos.TipoDeProyecto;
import com.ram.proyectos.dominio.Proyecto;
import com.ram.usuarios.Rol;
import com.ram.usuarios.TipoDeCuenta;
import com.ram.usuarios.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** El portfolio de software (ADR-022). */
class ServicioProyectosTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);

    private final ProyectosEnMemoria memoria = new ProyectosEnMemoria();
    private UsuarioAutenticado logueado = usuario(Rol.DUENO);
    private ServicioProyectos servicio;

    @BeforeEach
    void preparar() {
        servicio = new ServicioProyectos(memoria, () -> Optional.ofNullable(logueado),
                Clock.fixed(Instant.parse("2026-12-10T15:00:00Z"), ZoneOffset.UTC), ZoneId.of("America/Argentina/Buenos_Aires"));
    }

    @Test
    void elSlugSaleDelTitulo_yNoCambiaAlEditar() {
        UUID id = servicio.crear(datos("Sistema de turnos para un consultorio", true));
        assertThat(servicio.obtener(id).orElseThrow().slug()).isEqualTo("sistema-de-turnos-para-un-consultorio");

        UUID otro = servicio.crear(datos("Sistema de turnos para un consultorio", true));
        assertThat(servicio.obtener(otro).orElseThrow().slug()).isEqualTo("sistema-de-turnos-para-un-consultorio-2");

        servicio.editar(id, datos("Turnos online para un consultorio odontológico", true));
        assertThat(servicio.obtener(id).orElseThrow().slug()).isEqualTo("sistema-de-turnos-para-un-consultorio");
        assertThat(servicio.obtener(id).orElseThrow().titulo()).isEqualTo("Turnos online para un consultorio odontológico");
    }

    @Test
    void laTiendaVeSoloLosPublicados_delMasRecienteAlMasViejo() {
        UUID viejo = servicio.crear(conFecha(datos("Caja con lector de códigos", true), HOY.minusDays(40)));
        servicio.crear(datos("Borrador sin publicar", false));
        UUID nuevo = servicio.crear(conFecha(datos("Sitio web de una consultora", true), HOY.minusDays(3)));

        assertThat(servicio.publicados().stream().map(DatosProyecto::id).toList()).containsExactly(nuevo, viejo);
        assertThat(servicio.todos()).hasSize(3);
        assertThat(servicio.publicado("borrador-sin-publicar")).isEmpty();
        assertThat(servicio.publicado("caja-con-lector-de-codigos")).isPresent();
    }

    @Test
    void sinPermisoDelClienteNoSePuedePublicar() {
        ProyectoNuevo d = datos("Sitio web de una consultora", true);
        ProyectoNuevo sinPermiso = new ProyectoNuevo(d.tipo(), d.titulo(), d.cliente(), d.resumen(), d.desafio(), d.solucion(),
                d.resultado(), d.tecnologias(), d.enlace(), d.video(), d.fecha(), false, true);
        assertThatThrownBy(() -> servicio.crear(sinPermiso)).hasMessageContaining("permiso");
    }

    @Test
    void validaLosDatos() {
        ProyectoNuevo d = datos("Sitio web de una consultora", true);
        assertThatThrownBy(() -> servicio.crear(new ProyectoNuevo(null, d.titulo(), null, d.resumen(), d.desafio(), d.solucion(), null,
                List.of(), null, null, HOY, true, true))).hasMessageContaining("tipo");
        assertThatThrownBy(() -> servicio.crear(datos("Web", true))).hasMessageContaining("título");
        assertThatThrownBy(() -> servicio.crear(new ProyectoNuevo(d.tipo(), d.titulo(), null, "Corto", d.desafio(), d.solucion(), null,
                List.of(), null, null, HOY, true, true))).hasMessageContaining("resumen");
        assertThatThrownBy(() -> servicio.crear(conFecha(d, HOY.plusDays(1)))).hasMessageContaining("futura");
    }

    @Test
    void lasTecnologiasSeLimpian_sinRepetidas() {
        UUID id = servicio.crear(conTecnologias(datos("Sitio web de una consultora", true),
                List.of(" Next.js ", "Spring  Boot", "next.js", "", "PostgreSQL")));
        assertThat(servicio.obtener(id).orElseThrow().tecnologias()).containsExactly("Next.js", "Spring Boot", "PostgreSQL");

        assertThatThrownBy(() -> servicio.editar(id, conTecnologias(datos("Sitio web de una consultora", true), List.of("React, Vite"))))
                .hasMessageContaining("sin comas");
    }

    @Test
    void elEnlaceSeGuardaCompleto_ySoloDeUnSitioWeb() {
        UUID id = servicio.crear(conEnlace(datos("Sitio web de una consultora", true), "ramreparaciones.com.ar"));
        assertThat(servicio.obtener(id).orElseThrow().enlace()).isEqualTo("https://ramreparaciones.com.ar");

        servicio.editar(id, conEnlace(datos("Sitio web de una consultora", true), " "));
        assertThat(servicio.obtener(id).orElseThrow().enlace()).isNull();

        for (String malo : List.of("javascript:alert(1)", "ftp://sitio.com", "https://usuario:clave@sitio.com", "https://localhost",
                "https://sitio .com")) {
            assertThatThrownBy(() -> servicio.editar(id, conEnlace(datos("Sitio web de una consultora", true), malo)))
                    .hasMessageContaining("link del sitio");
        }
    }

    @Test
    void elVideoSeGuardaLimpio() {
        UUID id = servicio.crear(conVideo(datos("Caja con lector de códigos", true), "https://youtu.be/abcdefghijk?si=xyz"));
        assertThat(servicio.obtener(id).orElseThrow().video()).isEqualTo("https://www.youtube.com/watch?v=abcdefghijk");
    }

    @Test
    void lasFotosDeUnProyectoSinPublicarNoSeVenDesdeLaTienda() {
        UUID publicado = servicio.crear(datos("Sitio web de una consultora", true));
        UUID borrador = servicio.crear(datos("Caja con lector de códigos", false));
        UUID fotoPublica = servicio.agregarFoto(publicado, jpg());
        UUID fotoPrivada = servicio.agregarFoto(borrador, jpg());

        assertThat(servicio.fotoPublica(fotoPublica, true)).isPresent();
        assertThat(servicio.fotoPublica(fotoPrivada, true)).isEmpty();
        assertThat(servicio.foto(fotoPrivada, true)).isPresent();
    }

    @Test
    void fotos_ordenarBorrarYMaximo_yBorrarSeLasLleva() {
        UUID id = servicio.crear(datos("Sitio web de una consultora", true));
        UUID a = servicio.agregarFoto(id, jpg());
        UUID b = servicio.agregarFoto(id, jpg());

        servicio.ordenarFotos(id, List.of(b, a));
        assertThat(servicio.obtener(id).orElseThrow().fotos()).containsExactly(b, a);
        assertThatThrownBy(() -> servicio.ordenarFotos(id, List.of(b))).isInstanceOf(IllegalArgumentException.class);

        for (int i = 2; i < ServicioProyectos.FOTOS_MAXIMAS; i++) {
            servicio.agregarFoto(id, jpg());
        }
        assertThatThrownBy(() -> servicio.agregarFoto(id, jpg())).hasMessageContaining("hasta " + ServicioProyectos.FOTOS_MAXIMAS);

        servicio.borrar(id);
        assertThat(servicio.todos()).isEmpty();
        assertThat(servicio.foto(a, false)).isEmpty();
    }

    @Test
    void soloElDuenoCargaYPublica() {
        logueado = usuario(Rol.MOSTRADOR);
        assertThatThrownBy(() -> servicio.crear(datos("Sitio web de una consultora", true))).isInstanceOf(SinPermisoException.class);
    }

    private static ProyectoNuevo datos(String titulo, boolean publicado) {
        return new ProyectoNuevo(TipoDeProyecto.SITIO_WEB, titulo, "Consultora de seguridad laboral",
                "Un sitio institucional rápido, que aparece en Google y recibe consultas por WhatsApp.",
                "Necesitaban mostrar sus servicios y recibir consultas.", "Diseño, desarrollo y puesta en línea del sitio.",
                null, List.of("Next.js"), null, null, HOY, true, publicado);
    }

    private static ProyectoNuevo conFecha(ProyectoNuevo d, LocalDate fecha) {
        return new ProyectoNuevo(d.tipo(), d.titulo(), d.cliente(), d.resumen(), d.desafio(), d.solucion(), d.resultado(),
                d.tecnologias(), d.enlace(), d.video(), fecha, d.consentimiento(), d.publicado());
    }

    private static ProyectoNuevo conTecnologias(ProyectoNuevo d, List<String> tecnologias) {
        return new ProyectoNuevo(d.tipo(), d.titulo(), d.cliente(), d.resumen(), d.desafio(), d.solucion(), d.resultado(),
                tecnologias, d.enlace(), d.video(), d.fecha(), d.consentimiento(), d.publicado());
    }

    private static ProyectoNuevo conEnlace(ProyectoNuevo d, String enlace) {
        return new ProyectoNuevo(d.tipo(), d.titulo(), d.cliente(), d.resumen(), d.desafio(), d.solucion(), d.resultado(),
                d.tecnologias(), enlace, d.video(), d.fecha(), d.consentimiento(), d.publicado());
    }

    private static ProyectoNuevo conVideo(ProyectoNuevo d, String video) {
        return new ProyectoNuevo(d.tipo(), d.titulo(), d.cliente(), d.resumen(), d.desafio(), d.solucion(), d.resultado(),
                d.tecnologias(), d.enlace(), video, d.fecha(), d.consentimiento(), d.publicado());
    }

    private static ArchivoSubido jpg() {
        try {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            ImageIO.write(new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB), "jpeg", salida);
            return ArchivoSubido.revisar("t.jpg", salida.toByteArray(), Set.of(TipoDeArchivo.JPG));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static UsuarioAutenticado usuario(Rol rol) {
        return new UsuarioAutenticado(UUID.randomUUID(), UUID.randomUUID(), "X", TipoDeCuenta.PERSONAL, rol);
    }

    /** Como la base: ordena por fecha (y carga) del más nuevo al más viejo. */
    static final class ProyectosEnMemoria implements ProyectosRepositorio {
        private final Map<UUID, Proyecto> proyectos = new HashMap<>();
        private final Map<UUID, List<UUID>> fotos = new LinkedHashMap<>();
        private final Map<UUID, byte[]> archivos = new HashMap<>();
        private long carga;
        private final Map<UUID, Long> ordenDeCarga = new HashMap<>();

        @Override
        public List<Proyecto> todos() {
            List<Proyecto> lista = new ArrayList<>(proyectos.values());
            lista.sort(Comparator.comparing(Proyecto::fecha).thenComparing(t -> ordenDeCarga.get(t.id())).reversed());
            return lista;
        }

        @Override
        public Optional<Proyecto> porId(UUID id) {
            return Optional.ofNullable(proyectos.get(id));
        }

        @Override
        public Optional<Proyecto> porSlug(String slug) {
            return proyectos.values().stream().filter(t -> t.slug().equals(slug)).findFirst();
        }

        @Override
        public boolean existeSlug(String slug) {
            return porSlug(slug).isPresent();
        }

        @Override
        public void guardar(Proyecto proyecto) {
            ordenDeCarga.putIfAbsent(proyecto.id(), carga++);
            proyectos.put(proyecto.id(), proyecto);
        }

        @Override
        public void borrar(UUID id) {
            fotosDe(id).forEach(archivos::remove);
            fotos.remove(id);
            proyectos.remove(id);
        }

        @Override
        public List<UUID> fotosDe(UUID proyecto) {
            return List.copyOf(fotos.getOrDefault(proyecto, List.of()));
        }

        @Override
        public Map<UUID, List<UUID>> fotosDeTodos() {
            return fotos;
        }

        @Override
        public Optional<UUID> proyectoDeLaFoto(UUID foto) {
            return fotos.entrySet().stream().filter(e -> e.getValue().contains(foto)).map(Map.Entry::getKey).findFirst();
        }

        @Override
        public UUID agregarFoto(UUID proyecto, ImagenLista grande, ImagenLista chica) {
            UUID id = UUID.randomUUID();
            fotos.computeIfAbsent(proyecto, k -> new ArrayList<>()).add(id);
            archivos.put(id, chica.jpeg());
            return id;
        }

        @Override
        public void borrarFoto(UUID foto) {
            fotos.values().forEach(l -> l.remove(foto));
            archivos.remove(foto);
        }

        @Override
        public void ordenarFotos(UUID proyecto, List<UUID> orden) {
            fotos.put(proyecto, new ArrayList<>(orden));
        }

        @Override
        public Optional<byte[]> archivo(UUID foto, boolean chica) {
            return Optional.ofNullable(archivos.get(foto));
        }
    }
}
