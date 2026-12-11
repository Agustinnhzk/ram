/**
 * Módulo de tráfico (ADR-021): de dónde llega la gente a la tienda y cuántos terminan consultando por WhatsApp,
 * sin Google Analytics, sin cookies y sin datos personales. También los códigos QR de folletos y stickers.
 *
 * <p>Cada evento guarda solo el tipo, la fuente, la página y la hora. La IP se usa en memoria para el límite de
 * intentos y nunca se guarda. Como todo dato por taller, el filtro lo aplica la persistencia (ADR-005).
 */
@org.springframework.modulith.ApplicationModule(displayName = "Tráfico")
package com.ram.trafico;
