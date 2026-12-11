package com.ram.proyectos.dominio;

import java.net.URI;
import java.util.Locale;

/**
 * El link al sitio funcionando ("ramreparaciones.com.ar" o "https://..."). Se guarda siempre completo, con https://
 * si no lo trae. Solo http y https, con un dominio de verdad, sin usuario ni contraseña en el link.
 */
public final class Enlace {

    static final int LARGO_MAXIMO = 300;
    static final String ERROR = "Pegá el link del sitio, por ejemplo https://ramreparaciones.com.ar";

    private Enlace() {
    }

    /** null o vacío → sin enlace (null). */
    public static String limpiar(String texto) {
        String limpio = texto == null ? "" : texto.strip();
        if (limpio.isEmpty()) {
            return null;
        }
        if (!limpio.matches("(?i)^https?://.*")) {
            limpio = "https://" + limpio;
        }
        if (limpio.length() > LARGO_MAXIMO || limpio.chars().anyMatch(c -> Character.isWhitespace(c) || Character.isISOControl(c))) {
            throw new IllegalArgumentException(ERROR);
        }
        try {
            URI uri = new URI(limpio);
            String esquema = uri.getScheme().toLowerCase(Locale.ROOT);
            String host = uri.getHost();
            if (!(esquema.equals("https") || esquema.equals("http")) || host == null || !host.contains(".")
                    || uri.getRawUserInfo() != null) {
                throw new IllegalArgumentException(ERROR);
            }
            return limpio;
        } catch (java.net.URISyntaxException | RuntimeException e) {
            throw new IllegalArgumentException(ERROR);
        }
    }
}
