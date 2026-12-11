package com.ram.trafico.adaptadores.web;

import java.util.regex.Pattern;

/**
 * Buscadores, vistas previas de links (WhatsApp, Facebook, Telegram...) y programas: no son personas, no se cuentan.
 * Ojo: los navegadores de adentro de Instagram o Facebook ("Instagram", "FBAV") SÍ son personas.
 */
final class DeteccionDeBots {

    private static final Pattern BOT = Pattern.compile(
            "bot|crawl|spider|slurp|mediapartners|facebookexternalhit|facebookcatalog|whatsapp|telegram|discord|skype"
                    + "|preview|headless|lighthouse|pingdom|monitor|curl|wget|python|java/|okhttp|httpclient|go-http|axios|node-fetch",
            Pattern.CASE_INSENSITIVE);

    private DeteccionDeBots() {
    }

    /** Sin user agent también cuenta como bot: todos los navegadores lo mandan. */
    static boolean esBot(String userAgent) {
        return userAgent == null || userAgent.isBlank() || BOT.matcher(userAgent).find();
    }
}
