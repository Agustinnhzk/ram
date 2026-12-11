package com.ram.proyectos.adaptadores.web;

import com.ram.archivos.ArchivoInvalidoException;
import com.ram.archivos.ArchivoSubido;
import com.ram.archivos.TipoDeArchivo;
import com.ram.proyectos.DatosProyecto;
import com.ram.proyectos.ProyectoNoEncontradoException;
import com.ram.proyectos.ProyectoNuevo;
import com.ram.proyectos.Proyectos;
import com.ram.proyectos.SinPermisoException;
import com.ram.proyectos.TipoDeProyecto;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Proyectos de software (ADR-022).
 *
 * <pre>
 * GET    /api/publico/proyectos                       los publicados (forma de "Proyecto" en web/src/lib/api/tipos.ts)
 * GET    /api/publico/proyectos/{slug}                uno publicado
 * GET    /api/publico/fotos/proyectos/{id}?tam=chica  una foto de un proyecto publicado (JPEG); sin tam, la grande
 *
 * GET    /api/sistema/proyectos                       todos
 * GET    /api/sistema/proyectos/{id}
 * POST   /api/sistema/proyectos                       JSON con los datos → {"id": ...}
 * PUT    /api/sistema/proyectos/{id}                  JSON con los datos
 * DELETE /api/sistema/proyectos/{id}                  con sus fotos
 * POST   /api/sistema/proyectos/{id}/fotos            multipart "foto"
 * DELETE /api/sistema/proyectos/{id}/fotos/{foto}
 * PUT    /api/sistema/proyectos/{id}/fotos            {"orden": [id, ...]}
 * GET    /api/sistema/proyectos/fotos/{foto}?tam=chica  cualquier foto (también de los no publicados)
 * </pre>
 */
@RestController
class ProyectosController {

    private static final EnumSet<TipoDeArchivo> IMAGENES = EnumSet.of(TipoDeArchivo.JPG, TipoDeArchivo.PNG);
    /** Una foto nunca cambia (si se reemplaza, es otra con otro id): se puede guardar un año. */
    private static final CacheControl PARA_SIEMPRE = CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable();

    private final Proyectos proyectos;

    ProyectosController(Proyectos proyectos) {
        this.proyectos = proyectos;
    }

    // ─── Tienda ──────────────────────────────────────────────────────────────────────────────

    @GetMapping("/api/publico/proyectos")
    List<ProyectoPublicoJson> publicados() {
        return proyectos.publicados().stream().map(ProyectoPublicoJson::de).toList();
    }

    @GetMapping("/api/publico/proyectos/{slug}")
    ResponseEntity<ProyectoPublicoJson> publicado(@PathVariable String slug) {
        return proyectos.publicado(slug).map(p -> ResponseEntity.ok(ProyectoPublicoJson.de(p)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/api/publico/fotos/proyectos/{id}")
    ResponseEntity<byte[]> fotoPublica(@PathVariable UUID id, @RequestParam(required = false) String tam) {
        return jpeg(proyectos.fotoPublica(id, "chica".equals(tam)), PARA_SIEMPRE);
    }

    // ─── Sistema ─────────────────────────────────────────────────────────────────────────────

    @GetMapping("/api/sistema/proyectos")
    List<ProyectoJson> todos() {
        return proyectos.todos().stream().map(ProyectoJson::de).toList();
    }

    @GetMapping("/api/sistema/proyectos/{id}")
    ProyectoJson obtener(@PathVariable UUID id) {
        return proyectos.obtener(id).map(ProyectoJson::de).orElseThrow(() -> new ProyectoNoEncontradoException(id.toString()));
    }

    @PostMapping("/api/sistema/proyectos")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, UUID> crear(@RequestBody DatosJson datos) {
        return Map.of("id", proyectos.crear(datos.aDominio()));
    }

    @PutMapping("/api/sistema/proyectos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void editar(@PathVariable UUID id, @RequestBody DatosJson datos) {
        proyectos.editar(id, datos.aDominio());
    }

    @DeleteMapping("/api/sistema/proyectos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void borrar(@PathVariable UUID id) {
        proyectos.borrar(id);
    }

    @PostMapping(value = "/api/sistema/proyectos/{id}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, UUID> agregarFoto(@PathVariable UUID id, @RequestPart(required = false) MultipartFile foto) throws IOException {
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Elegí una foto");
        }
        ArchivoSubido archivo = ArchivoSubido.revisar(foto.getOriginalFilename(), foto.getBytes(), IMAGENES,
                ArchivoSubido.TAMANO_MAXIMO_FOTO);
        return Map.of("id", proyectos.agregarFoto(id, archivo));
    }

    @DeleteMapping("/api/sistema/proyectos/{id}/fotos/{foto}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void borrarFoto(@PathVariable UUID id, @PathVariable UUID foto) {
        proyectos.borrarFoto(id, foto);
    }

    @PutMapping("/api/sistema/proyectos/{id}/fotos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void ordenarFotos(@PathVariable UUID id, @RequestBody OrdenJson orden) {
        proyectos.ordenarFotos(id, orden.orden());
    }

    /** No es pública: puede ser de un proyecto sin publicar. Se cachea solo en el navegador de quien la ve. */
    @GetMapping("/api/sistema/proyectos/fotos/{foto}")
    ResponseEntity<byte[]> foto(@PathVariable UUID foto, @RequestParam(required = false) String tam) {
        return jpeg(proyectos.foto(foto, "chica".equals(tam)), CacheControl.maxAge(Duration.ofDays(30)).cachePrivate());
    }

    private static ResponseEntity<byte[]> jpeg(Optional<byte[]> foto, CacheControl cache) {
        return foto.map(bytes -> ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).cacheControl(cache).body(bytes))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    static String urlPublica(UUID foto, boolean chica) {
        return "/api/publico/fotos/proyectos/" + foto + (chica ? "?tam=chica" : "");
    }

    static String urlDelSistema(UUID foto, boolean chica) {
        return "/api/sistema/proyectos/fotos/" + foto + (chica ? "?tam=chica" : "");
    }

    // ─── Errores (solo de este controller) ────────────────────────────────────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> datosInvalidos(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "datos_invalidos", "detalle", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> jsonInvalido() {
        return ResponseEntity.badRequest().body(Map.of("error", "datos_invalidos", "detalle", "Revisá los datos del proyecto"));
    }

    @ExceptionHandler(ArchivoInvalidoException.class)
    ResponseEntity<Map<String, String>> archivoInvalido(ArchivoInvalidoException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "archivo_invalido", "detalle", e.getMessage()));
    }

    @ExceptionHandler(ProyectoNoEncontradoException.class)
    ResponseEntity<Map<String, String>> noEncontrado() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "proyecto_no_encontrado"));
    }

    @ExceptionHandler(SinPermisoException.class)
    ResponseEntity<Map<String, String>> sinPermiso(SinPermisoException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "sin_permiso", "detalle", e.getMessage()));
    }

    // ─── JSON ─────────────────────────────────────────────────────────────────────────────────

    /**
     * La forma de "Proyecto" en web/src/lib/api/tipos.ts. Sin el permiso (es del taller).
     * tipo en minúscula y con guiones, como el resto de la tienda ("sitio-web", "punto-de-venta").
     */
    record ProyectoPublicoJson(String slug, String titulo, String tipo, String cliente, String resumen, LocalDate fecha,
                               String desafio, String solucion, String resultado, List<String> tecnologias, String enlace,
                               String video, String imagen, String miniatura, List<String> imagenes) {
        static ProyectoPublicoJson de(DatosProyecto p) {
            UUID principal = p.fotos().isEmpty() ? null : p.fotos().getFirst();
            return new ProyectoPublicoJson(p.slug(), p.titulo(), p.tipo().name().toLowerCase(Locale.ROOT).replace('_', '-'),
                    p.cliente(), p.resumen(), p.fecha(), p.desafio(), p.solucion(), p.resultado(), p.tecnologias(), p.enlace(),
                    p.video(),
                    principal == null ? null : urlPublica(principal, false),
                    principal == null ? null : urlPublica(principal, true),
                    p.fotos().stream().map(f -> urlPublica(f, false)).toList());
        }
    }

    record FotoJson(UUID id, String url) {
    }

    record ProyectoJson(UUID id, String slug, TipoDeProyecto tipo, String titulo, String cliente, String resumen, String desafio,
                        String solucion, String resultado, List<String> tecnologias, String enlace, String video, LocalDate fecha,
                        boolean consentimiento, boolean publicado, String miniatura, List<FotoJson> fotos) {
        static ProyectoJson de(DatosProyecto p) {
            return new ProyectoJson(p.id(), p.slug(), p.tipo(), p.titulo(), p.cliente(), p.resumen(), p.desafio(), p.solucion(),
                    p.resultado(), p.tecnologias(), p.enlace(), p.video(), p.fecha(), p.consentimiento(), p.publicado(),
                    p.fotos().isEmpty() ? null : urlDelSistema(p.fotos().getFirst(), true),
                    p.fotos().stream().map(f -> new FotoJson(f, urlDelSistema(f, true))).toList());
        }
    }

    record DatosJson(TipoDeProyecto tipo, String titulo, String cliente, String resumen, String desafio, String solucion,
                     String resultado, List<String> tecnologias, String enlace, String video, LocalDate fecha, Boolean consentimiento,
                     Boolean publicado) {
        ProyectoNuevo aDominio() {
            return new ProyectoNuevo(tipo, titulo, cliente, resumen, desafio, solucion, resultado, tecnologias, enlace, video, fecha,
                    Boolean.TRUE.equals(consentimiento), Boolean.TRUE.equals(publicado));
        }
    }

    record OrdenJson(List<UUID> orden) {
    }
}
