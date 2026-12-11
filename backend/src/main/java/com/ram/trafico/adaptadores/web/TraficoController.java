package com.ram.trafico.adaptadores.web;

import com.ram.trafico.CodigoQrNoEncontradoException;
import com.ram.trafico.DatosCodigoQr;
import com.ram.trafico.ResumenDeTrafico;
import com.ram.trafico.SinPermisoException;
import com.ram.trafico.TipoDeEvento;
import com.ram.trafico.Trafico;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Medición de tráfico propia (ADR-021).
 *
 * <pre>
 * POST /api/publico/trafico/eventos         {"tipo": "VISITA" | "CLIC_WHATSAPP", "fuente", "pagina"} → 204
 * POST /api/publico/trafico/qr/{codigo}     → {"destino": "/servicios"} (cuenta el escaneo) | 404 si no existe
 * GET  /api/publico/trafico/qr/{codigo}     → lo mismo, sin contar (bots)
 *
 * GET  /api/sistema/trafico/resumen?desde=2026-11-01&amp;hasta=2026-11-30
 * GET  /api/sistema/trafico/codigos-qr
 * POST /api/sistema/trafico/codigos-qr              {"codigo", "descripcion", "destino"} → 201 {"codigo"}
 * PUT  /api/sistema/trafico/codigos-qr/{codigo}     {"descripcion", "destino"}
 * </pre>
 *
 * <p>Los públicos no piden CSRF (ver SeguridadConfig): son anónimos, sin sesión, y el clic de WhatsApp sale con
 * sendBeacon, que no puede mandar el token. Lo que los protege es la validación y el límite por IP.
 * Un bot no suma: su evento se ignora (204) y su escaneo devuelve el destino sin contarlo. El mismo escaneo
 * repetido (la misma persona, el mismo código, dentro de 10 minutos) tampoco: ver EscaneosRepetidos.
 */
@RestController
class TraficoController {

    private final Trafico trafico;
    private final LimitadorDeEventos limitador;
    private final EscaneosRepetidos repetidos;

    TraficoController(Trafico trafico, LimitadorDeEventos limitador, EscaneosRepetidos repetidos) {
        this.trafico = trafico;
        this.limitador = limitador;
        this.repetidos = repetidos;
    }

    @PostMapping("/api/publico/trafico/eventos")
    ResponseEntity<Void> registrar(@RequestBody EventoJson evento, HttpServletRequest request) {
        if (DeteccionDeBots.esBot(request.getHeader("User-Agent"))) {
            return ResponseEntity.noContent().build();
        }
        if (!limitador.puedeRegistrar(request.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        trafico.registrar(evento.tipo(), evento.fuente(), evento.pagina());
        return ResponseEntity.noContent().build();
    }

    /** Cuenta el escaneo (salvo bots, límite por IP o el mismo escaneo repetido) y devuelve el destino. */
    @PostMapping("/api/publico/trafico/qr/{codigo}")
    ResponseEntity<Map<String, String>> escanear(@PathVariable String codigo, HttpServletRequest request) {
        String agente = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();
        boolean contar = !DeteccionDeBots.esBot(agente)
                && limitador.puedeRegistrar(ip)
                && repetidos.esNuevo(codigo, ip, agente);
        return conDestino(contar ? trafico.escanear(codigo) : trafico.destino(codigo));
    }

    /** Solo el destino, sin contar nada: para bots y vistas previas (la tienda decide antes de llamar). */
    @GetMapping("/api/publico/trafico/qr/{codigo}")
    ResponseEntity<Map<String, String>> destino(@PathVariable String codigo) {
        return conDestino(trafico.destino(codigo));
    }

    private static ResponseEntity<Map<String, String>> conDestino(java.util.Optional<String> destino) {
        return destino
                .map(d -> ResponseEntity.ok(Map.of("destino", d)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "codigo_no_encontrado")));
    }

    @GetMapping("/api/sistema/trafico/resumen")
    ResumenJson resumen(@RequestParam LocalDate desde, @RequestParam LocalDate hasta) {
        return ResumenJson.de(trafico.resumen(desde, hasta));
    }

    @GetMapping("/api/sistema/trafico/codigos-qr")
    List<DatosCodigoQr> codigos() {
        return trafico.codigos();
    }

    /** Devuelve el código como quedó guardado (en minúsculas). */
    @PostMapping("/api/sistema/trafico/codigos-qr")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, String> crear(@RequestBody DatosCodigoQr codigo) {
        trafico.crearCodigo(codigo);
        return Map.of("codigo", codigo.codigo().strip().toLowerCase(java.util.Locale.ROOT));
    }

    @PutMapping("/api/sistema/trafico/codigos-qr/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void editar(@PathVariable String codigo, @RequestBody DatosCodigoQr datos) {
        trafico.editarCodigo(codigo, datos.descripcion(), datos.destino());
    }

    // ─── Errores (solo de este controller) ────────────────────────────────────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> datosInvalidos(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "datos_invalidos", "detalle", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> jsonInvalido() {
        return ResponseEntity.badRequest().body(Map.of("error", "datos_invalidos", "detalle", "Revisá los datos"));
    }

    @ExceptionHandler(CodigoQrNoEncontradoException.class)
    ResponseEntity<Map<String, String>> noEncontrado() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "codigo_no_encontrado"));
    }

    @ExceptionHandler(SinPermisoException.class)
    ResponseEntity<Map<String, String>> sinPermiso(SinPermisoException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "sin_permiso", "detalle", e.getMessage()));
    }

    // ─── JSON ─────────────────────────────────────────────────────────────────────────────────

    record EventoJson(TipoDeEvento tipo, String fuente, String pagina) {
    }

    /** Con llegadas y conversión ya calculadas, para que el sistema solo muestre. */
    record FilaJson(String fuente, long visitas, long escaneos, long clicsWhatsapp, long llegadas, double conversion) {
        static FilaJson de(ResumenDeTrafico.Fila f) {
            return new FilaJson(f.fuente(), f.visitas(), f.escaneos(), f.clicsWhatsapp(), f.llegadas(), f.conversion());
        }
    }

    record ResumenJson(List<FilaJson> fuentes, FilaJson total) {
        static ResumenJson de(ResumenDeTrafico r) {
            return new ResumenJson(r.fuentes().stream().map(FilaJson::de).toList(), FilaJson.de(r.total()));
        }
    }
}
