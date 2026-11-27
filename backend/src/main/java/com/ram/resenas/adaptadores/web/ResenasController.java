package com.ram.resenas.adaptadores.web;

import com.ram.resenas.DatosResena;
import com.ram.resenas.ResenaNoEncontradaException;
import com.ram.resenas.ResenaNueva;
import com.ram.resenas.Resenas;
import com.ram.resenas.SinPermisoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reseñas de clientes (ADR-019).
 *
 * <pre>
 * GET    /api/publico/resenas         las publicadas (forma de "Resena" en web/src/lib/api/tipos.ts)
 *
 * GET    /api/sistema/resenas         todas
 * POST   /api/sistema/resenas         {"autor", "estrellas", "texto", "fecha", "publicada"} → {"id": ...}
 * PUT    /api/sistema/resenas/{id}
 * DELETE /api/sistema/resenas/{id}
 * </pre>
 */
@RestController
class ResenasController {

    private final Resenas resenas;

    ResenasController(Resenas resenas) {
        this.resenas = resenas;
    }

    @GetMapping("/api/publico/resenas")
    List<ResenaPublicaJson> publicadas() {
        return resenas.publicadas().stream().map(ResenaPublicaJson::de).toList();
    }

    @GetMapping("/api/sistema/resenas")
    List<DatosResena> todas() {
        return resenas.todas();
    }

    @PostMapping("/api/sistema/resenas")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, UUID> crear(@RequestBody ResenaJson datos) {
        return Map.of("id", resenas.crear(datos.aDominio()));
    }

    @PutMapping("/api/sistema/resenas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void editar(@PathVariable UUID id, @RequestBody ResenaJson datos) {
        resenas.editar(id, datos.aDominio());
    }

    @DeleteMapping("/api/sistema/resenas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void borrar(@PathVariable UUID id) {
        resenas.borrar(id);
    }

    // ─── Errores (solo de este controller) ────────────────────────────────────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> datosInvalidos(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "datos_invalidos", "detalle", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> jsonInvalido() {
        return ResponseEntity.badRequest().body(Map.of("error", "datos_invalidos", "detalle", "Revisá los datos de la reseña"));
    }

    @ExceptionHandler(ResenaNoEncontradaException.class)
    ResponseEntity<Map<String, String>> noEncontrada() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "resena_no_encontrada"));
    }

    @ExceptionHandler(SinPermisoException.class)
    ResponseEntity<Map<String, String>> sinPermiso(SinPermisoException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "sin_permiso", "detalle", e.getMessage()));
    }

    // ─── JSON ─────────────────────────────────────────────────────────────────────────────────

    /** Para la tienda: sin el id ni si está publicada (llega solo lo publicado). */
    record ResenaPublicaJson(String autor, int estrellas, String texto, LocalDate fecha) {
        static ResenaPublicaJson de(DatosResena r) {
            return new ResenaPublicaJson(r.autor(), r.estrellas(), r.texto(), r.fecha());
        }
    }

    /** estrellas como Integer: si no viene, la validación del dominio dice "van de 1 a 5" en vez de un error de JSON. */
    record ResenaJson(String autor, Integer estrellas, String texto, LocalDate fecha, Boolean publicada) {
        ResenaNueva aDominio() {
            return new ResenaNueva(autor, estrellas == null ? 0 : estrellas, texto, fecha, publicada == null || publicada);
        }
    }
}
