/**
 * Medición de tráfico propia (ADR-021): de dónde llega la gente y cuántos terminan escribiendo por WhatsApp.
 * Sin cookies ni datos personales: se guarda solo la fuente ("google", "instagram", "sticker"...), la página y
 * la hora. La fuente se decide una vez por sesión (sessionStorage: se borra al cerrar la pestaña).
 *
 * Orden para decidir la fuente:
 *   1. ?ref=ig o ?utm_source=instagram → lo que diga el link. Si además trae qr=1, vino de un QR o link corto
 *      (/q/ig): el escaneo ya se contó ahí, así que no suma otra visita.
 *   2. El sitio de donde vino (document.referrer): google, instagram, facebook...
 *   3. Nada de eso → "directo" (escribió la dirección, un favorito, o una app que no avisa de dónde viene).
 */

export const CLAVE_DE_SESION = "ram-trafico-fuente";

const VALIDA = /^[a-z0-9_-]{1,40}$/;

/** Sitios conocidos → nombre de la fuente. Se busca por el final del dominio (www.google.com.ar → google). */
const SITIOS: [RegExp, string][] = [
  [/(^|\.)google\.[a-z.]+$/, "google"],
  [/(^|\.)bing\.com$/, "bing"],
  [/(^|\.)duckduckgo\.com$/, "duckduckgo"],
  [/(^|\.)yahoo\.com$/, "yahoo"],
  [/(^|\.)instagram\.com$/, "instagram"],
  [/(^|\.)(facebook\.com|fb\.com|fb\.me)$/, "facebook"],
  [/(^|\.)(whatsapp\.com|wa\.me)$/, "wa"],
  [/(^|\.)(youtube\.com|youtu\.be)$/, "youtube"],
  [/(^|\.)tiktok\.com$/, "tiktok"],
  [/(^|\.)(x\.com|twitter\.com|t\.co)$/, "twitter"],
  [/(^|\.)linkedin\.com$/, "linkedin"],
  [/(^|\.)mercadolibre\.com(\.ar)?$/, "mercadolibre"],
];

/** Lo que no es el nombre del sitio en un dominio: "tienda.com.ar" → "tienda". */
const TERMINACIONES = new Set(["com", "net", "org", "gob", "gov", "edu", "ar", "io", "co", "app", "info", "tur", "int", "mil"]);

/** Limpia una fuente que vino en el link. Inválida (con espacios, símbolos o muy larga) = null. */
export function limpiarFuente(valor: string | null | undefined): string | null {
  const limpia = (valor ?? "").trim().toLowerCase();
  return VALIDA.test(limpia) ? limpia : null;
}

/** El sitio de donde vino → fuente. Del mismo sitio (o su sistema) = null: es la misma visita, no una nueva. */
export function fuenteDelReferente(referente: string, hostPropio: string): string | null {
  let host: string;
  try {
    host = new URL(referente).hostname.toLowerCase();
  } catch {
    return null;
  }
  if (!host) return null;
  const propio = hostPropio.toLowerCase().replace(/^www\./, "");
  if (host === propio || host.endsWith(`.${propio}`)) return null;
  for (const [patron, fuente] of SITIOS) if (patron.test(host)) return fuente;
  // Un sitio que no está en la lista: su nombre ("diarioelciudadano.com.ar" → "diarioelciudadano").
  const partes = host.replace(/^www\./, "").split(".");
  while (partes.length > 1 && TERMINACIONES.has(partes.at(-1)!)) partes.pop();
  return limpiarFuente(partes.at(-1)?.replace(/[^a-z0-9-]/g, "").slice(0, 40)) ?? "otro-sitio";
}

export type Llegada = {
  fuente: string;
  /** false = no se cuenta como visita nueva (vino de un QR, ya contado, o del mismo sitio). */
  contarVisita: boolean;
};

/** Decide la fuente de una sesión nueva. */
export function llegada(parametros: URLSearchParams, referente: string, hostPropio: string): Llegada {
  const ref = limpiarFuente(parametros.get("ref"));
  if (ref && parametros.get("qr") === "1") return { fuente: ref, contarVisita: false };

  const delLink = ref ?? limpiarFuente(parametros.get("utm_source"));
  if (delLink) return { fuente: delLink, contarVisita: true };

  if (referente) {
    const delSitio = fuenteDelReferente(referente, hostPropio);
    if (delSitio) return { fuente: delSitio, contarVisita: true };
    // Vino de otra página del mismo sitio en una pestaña nueva: es la misma visita.
    try {
      if (new URL(referente).hostname) return { fuente: "directo", contarVisita: false };
    } catch {
      /* referente roto: como si no hubiera */
    }
  }
  return { fuente: "directo", contarVisita: true };
}

/** Robots, vistas previas y navegadores automatizados: no cuentan. */
const BOT = /bot|crawl|spider|slurp|mediapartners|facebookexternalhit|facebookcatalog|whatsapp|telegram|discord|skype|preview|headless|lighthouse|pingdom|monitor/i;

export function esBot(agente: string, automatizado: boolean): boolean {
  return automatizado || !agente || BOT.test(agente);
}

/** Un link a WhatsApp (los de "Escribinos", "Consultar", el botón flotante...). */
export function esLinkDeWhatsApp(href: string): boolean {
  try {
    const host = new URL(href).hostname.toLowerCase();
    return host === "wa.me" || host === "api.whatsapp.com" || host === "web.whatsapp.com";
  } catch {
    return false;
  }
}

/** Saca de la dirección los parámetros propios (qr, ref), para que un link copiado no arrastre la fuente. */
export function sinParametrosPropios(url: URL): string | null {
  if (!url.searchParams.has("qr") && !url.searchParams.has("ref")) return null;
  url.searchParams.delete("qr");
  url.searchParams.delete("ref");
  return url.pathname + url.search + url.hash;
}
