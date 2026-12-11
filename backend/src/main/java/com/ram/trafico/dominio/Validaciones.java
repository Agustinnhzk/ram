package com.ram.trafico.dominio;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Las reglas de los datos que llegan de afuera (de cualquier navegador). Los mensajes se le pueden mostrar al Dueño
 * en el sistema; a la tienda le llega un 400 que ignora.
 */
public final class Validaciones {

    public static final int FUENTE_MAXIMA = 40;
    public static final int PAGINA_MAXIMA = 200;
    public static final int CODIGO_MAXIMO = 30;
    public static final int DESTINO_MAXIMO = 500;
    public static final int DESCRIPCION_MAXIMA = 120;

    private static final Pattern NOMBRE = Pattern.compile("[a-z0-9_-]+");
    private static final Pattern CARACTERES_DE_CONTROL = Pattern.compile("[\\p{Cntrl}\\s\\\\]");

    private Validaciones() {
    }

    /** " Instagram " → "instagram". Solo letras sin tilde, números, - y _. */
    public static String fuente(String texto) {
        return nombre(texto, "La fuente", FUENTE_MAXIMA);
    }

    /** Igual que la fuente (el código es la fuente de sus escaneos), pero más corto: va impreso. */
    public static String codigo(String texto) {
        return nombre(texto, "El código", CODIGO_MAXIMO);
    }

    private static String nombre(String texto, String que, int maximo) {
        String limpio = texto == null ? "" : texto.strip().toLowerCase(Locale.ROOT);
        if (limpio.isEmpty() || limpio.length() > maximo || !NOMBRE.matcher(limpio).matches()) {
            throw new IllegalArgumentException(que + " tiene que tener de 1 a " + maximo
                    + " caracteres: letras sin tildes, números, guiones o guiones bajos");
        }
        return limpio;
    }

    /**
     * "/productos/kit?x=1#arriba" → "/productos/kit". Sin los parámetros: así no se guarda nada que venga en la URL.
     * Si es muy larga se corta (una página rara no tiene que hacer perder la visita).
     */
    public static String pagina(String texto) {
        String ruta = texto == null ? "" : texto.strip();
        int corte = indiceDeCorte(ruta);
        ruta = ruta.substring(0, corte);
        if (!ruta.startsWith("/") || CARACTERES_DE_CONTROL.matcher(ruta).find()) {
            throw new IllegalArgumentException("La página tiene que ser una ruta de la web");
        }
        return ruta.length() > PAGINA_MAXIMA ? ruta.substring(0, PAGINA_MAXIMA) : ruta;
    }

    private static int indiceDeCorte(String ruta) {
        int signo = ruta.indexOf('?');
        int numeral = ruta.indexOf('#');
        int corte = ruta.length();
        if (signo >= 0) {
            corte = Math.min(corte, signo);
        }
        if (numeral >= 0) {
            corte = Math.min(corte, numeral);
        }
        return corte;
    }

    /**
     * A dónde lleva un QR. Dos opciones, nada más:
     * <ul>
     *   <li>una ruta de la propia web, con parámetros si hacen falta ("/productos?categoria=camaras");</li>
     *   <li>un chat de WhatsApp: {@code https://wa.me/...} o {@code https://api.whatsapp.com/...}.</li>
     * </ul>
     * Nunca otro sitio: si /q/ aceptara cualquier dirección, alguien podría usar el dominio del taller para
     * disfrazar un link trucho (una "redirección abierta"). Tampoco "//otro.com" (el navegador lo toma como otro
     * dominio), barras invertidas ni espacios (el texto de WhatsApp va codificado: %20).
     */
    public static String destino(String texto) {
        String limpio = texto == null ? "" : texto.strip();
        if (limpio.isEmpty()) {
            return "/";
        }
        if (limpio.length() > DESTINO_MAXIMO) {
            throw new IllegalArgumentException("El destino no puede superar " + DESTINO_MAXIMO + " caracteres");
        }
        boolean rutaPropia = limpio.startsWith("/") && !limpio.startsWith("//");
        if (CARACTERES_DE_CONTROL.matcher(limpio).find() || !(rutaPropia || esWhatsApp(limpio))) {
            throw new IllegalArgumentException("El destino tiene que ser una página de la web, que empiece con / (por ejemplo "
                    + "/servicios), o un link de WhatsApp (https://wa.me/...)");
        }
        return limpio;
    }

    /** https://wa.me/5493411234567?text=... o https://api.whatsapp.com/send?..., sin usuario ni puerto raros. */
    public static boolean esWhatsApp(String destino) {
        try {
            URI uri = new URI(destino);
            return "https".equals(uri.getScheme())
                    && ("wa.me".equals(uri.getHost()) || "api.whatsapp.com".equals(uri.getHost()))
                    && uri.getRawUserInfo() == null
                    && uri.getPort() == -1;
        } catch (URISyntaxException | RuntimeException e) {
            return false;
        }
    }

    public static String descripcion(String texto) {
        String limpio = texto == null ? "" : texto.strip();
        if (limpio.length() > DESCRIPCION_MAXIMA) {
            throw new IllegalArgumentException("La descripción no puede superar " + DESCRIPCION_MAXIMA + " caracteres");
        }
        return limpio;
    }
}
