package com.ram.trafico;

public enum TipoDeEvento {
    /** Llegó a la web (primera página de la sesión). */
    VISITA,
    /** Llegó por un código QR o un link corto /q/... (cuenta como su llegada: no se suma además una visita). */
    ESCANEO_QR,
    /** Tocó un link a WhatsApp. */
    CLIC_WHATSAPP
}
