package com.ram.trafico;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Puerto de entrada del módulo. Siempre sobre el taller de la request actual. */
public interface Trafico {

    /**
     * Para la tienda: una visita o un clic de WhatsApp. Los escaneos se registran con {@link #escanear}.
     *
     * @throws IllegalArgumentException si el tipo no se puede registrar así, o la fuente o la página no son válidas
     */
    void registrar(TipoDeEvento tipo, String fuente, String pagina);

    /**
     * Registra el escaneo de un QR y devuelve a dónde mandar a la persona. Vacío si el código no existe.
     * Si el destino es WhatsApp, cuenta también un clic de WhatsApp.
     */
    Optional<String> escanear(String codigo);

    /** A dónde lleva un código, SIN contar el escaneo (bots, o alguien que pasó el límite de intentos). */
    Optional<String> destino(String codigo);

    /**
     * Solo el Dueño. Por fuente, entre dos días (incluidos, en hora de Argentina).
     *
     * @throws IllegalArgumentException si el rango está al revés o es de más de un año
     */
    ResumenDeTrafico resumen(LocalDate desde, LocalDate hasta);

    /** Solo el Dueño: los códigos QR del taller, por código. */
    List<DatosCodigoQr> codigos();

    /** Solo el Dueño. @throws IllegalArgumentException si el código ya existe o algún dato no es válido */
    void crearCodigo(DatosCodigoQr codigo);

    /** Solo el Dueño. El código no cambia (está impreso): solo la descripción y el destino. */
    void editarCodigo(String codigo, String descripcion, String destino);
}
