package com.ram.proyectos.dominio;

import com.ram.proyectos.ProyectoNuevo;
import com.ram.proyectos.TipoDeProyecto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

/** Un proyecto de software del portfolio, con sus reglas. */
public final class Proyecto {

    static final int LARGO_TITULO = 120;
    static final int LARGO_CLIENTE = 80;
    static final int LARGO_RESUMEN = 220;
    static final int LARGO_TEXTO = 1500;

    private final UUID id;
    private final String slug;
    private final Instant creadoEn;
    private TipoDeProyecto tipo;
    private String titulo;
    private String cliente;
    private String resumen;
    private String desafio;
    private String solucion;
    private String resultado;
    private List<String> tecnologias;
    private String enlace;
    private String video;
    private LocalDate fecha;
    private boolean consentimiento;
    private boolean publicado;

    public Proyecto(UUID id, String slug, Instant creadoEn, TipoDeProyecto tipo, String titulo, String cliente, String resumen,
                    String desafio, String solucion, String resultado, List<String> tecnologias, String enlace, String video,
                    LocalDate fecha, boolean consentimiento, boolean publicado) {
        this.id = Objects.requireNonNull(id);
        this.slug = Objects.requireNonNull(slug);
        this.creadoEn = Objects.requireNonNull(creadoEn);
        this.tipo = tipo;
        this.titulo = titulo;
        this.cliente = cliente;
        this.resumen = resumen;
        this.desafio = desafio;
        this.solucion = solucion;
        this.resultado = resultado;
        this.tecnologias = tecnologias == null ? List.of() : List.copyOf(tecnologias);
        this.enlace = enlace;
        this.video = video;
        this.fecha = fecha;
        this.consentimiento = consentimiento;
        this.publicado = publicado;
    }

    /** El slug sale del título y no cambia al editar: un link que ya se compartió o que Google conoce sigue andando. */
    public static Proyecto nuevo(ProyectoNuevo datos, LocalDate hoy, Instant ahora, Predicate<String> existeSlug) {
        Proyecto proyecto = new Proyecto(UUID.randomUUID(), "pendiente", ahora, null, null, null, null, null, null, null,
                List.of(), null, null, null, false, false);
        proyecto.editar(datos, hoy);
        return proyecto.conSlug(Slug.libre(proyecto.titulo, existeSlug));
    }

    private Proyecto conSlug(String slug) {
        return new Proyecto(id, slug, creadoEn, tipo, titulo, cliente, resumen, desafio, solucion, resultado, tecnologias, enlace,
                video, fecha, consentimiento, publicado);
    }

    public void editar(ProyectoNuevo datos, LocalDate hoy) {
        Objects.requireNonNull(datos, "Faltan los datos del proyecto");
        if (datos.tipo() == null) {
            throw new IllegalArgumentException("Elegí qué tipo de proyecto es");
        }
        String titulo = obligatorio(datos.titulo(), 5, LARGO_TITULO,
                "Escribí un título, por ejemplo \"Sistema de turnos para un consultorio\" (de 5 a " + LARGO_TITULO + " caracteres)");
        String resumen = obligatorio(datos.resumen(), 20, LARGO_RESUMEN,
                "Escribí un resumen de una o dos oraciones (de 20 a " + LARGO_RESUMEN + " caracteres): es lo que se ve en la tarjeta y en Google");
        String desafio = obligatorio(datos.desafio(), 3, LARGO_TEXTO, "Contá qué necesitaba el cliente (hasta " + LARGO_TEXTO + " caracteres)");
        String solucion = obligatorio(datos.solucion(), 3, LARGO_TEXTO, "Contá qué se hizo (hasta " + LARGO_TEXTO + " caracteres)");
        String resultado = opcional(datos.resultado(), LARGO_TEXTO, "El resultado puede tener hasta " + LARGO_TEXTO + " caracteres");
        String cliente = opcional(datos.cliente(), LARGO_CLIENTE, "El cliente o rubro puede tener hasta " + LARGO_CLIENTE + " caracteres");
        List<String> tecnologias = Tecnologias.limpiar(datos.tecnologias());
        String enlace = Enlace.limpiar(datos.enlace());
        String video = Video.limpiar(datos.video());
        LocalDate fecha = datos.fecha() == null ? hoy : datos.fecha();
        if (fecha.isAfter(hoy)) {
            throw new IllegalArgumentException("La fecha del proyecto no puede ser futura");
        }
        if (datos.publicado() && !datos.consentimiento()) {
            throw new IllegalArgumentException("Para publicarlo, marcá que el cliente dio permiso");
        }
        this.tipo = datos.tipo();
        this.titulo = titulo;
        this.cliente = cliente;
        this.resumen = resumen;
        this.desafio = desafio;
        this.solucion = solucion;
        this.resultado = resultado;
        this.tecnologias = tecnologias;
        this.enlace = enlace;
        this.video = video;
        this.fecha = fecha;
        this.consentimiento = datos.consentimiento();
        this.publicado = datos.publicado();
    }

    private static String obligatorio(String texto, int minimo, int maximo, String error) {
        String limpio = texto == null ? "" : texto.strip();
        if (limpio.length() < minimo || limpio.length() > maximo) {
            throw new IllegalArgumentException(error);
        }
        return limpio;
    }

    private static String opcional(String texto, int maximo, String error) {
        String limpio = texto == null ? "" : texto.strip();
        if (limpio.length() > maximo) {
            throw new IllegalArgumentException(error);
        }
        return limpio.isEmpty() ? null : limpio;
    }

    public UUID id() {
        return id;
    }

    public String slug() {
        return slug;
    }

    public Instant creadoEn() {
        return creadoEn;
    }

    public TipoDeProyecto tipo() {
        return tipo;
    }

    public String titulo() {
        return titulo;
    }

    public String cliente() {
        return cliente;
    }

    public String resumen() {
        return resumen;
    }

    public String desafio() {
        return desafio;
    }

    public String solucion() {
        return solucion;
    }

    public String resultado() {
        return resultado;
    }

    public List<String> tecnologias() {
        return tecnologias;
    }

    public String enlace() {
        return enlace;
    }

    public String video() {
        return video;
    }

    public LocalDate fecha() {
        return fecha;
    }

    public boolean consentimiento() {
        return consentimiento;
    }

    public boolean publicado() {
        return publicado;
    }
}
