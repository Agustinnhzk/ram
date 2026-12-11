/**
 * Módulo de proyectos de software (ADR-022): el portfolio de desarrollo que se publica en la tienda
 * (/desarrollo-de-software), como los trabajos realizados pero de software: sitios, sistemas de gestión, cajas...
 *
 * <p>Se cargan a mano desde el sistema, con fotos y video. Se publican solo con el permiso del cliente.
 * Como todo dato por taller, el filtro lo aplica la persistencia (ADR-005).
 */
@org.springframework.modulith.ApplicationModule(displayName = "Proyectos de software")
package com.ram.proyectos;
