import { URL_TIENDA } from "./reparaciones";

/** Hoy en Argentina, como "2026-12-02". */
export function hoyEnArgentina(): string {
  return new Intl.DateTimeFormat("en-CA", { timeZone: "America/Argentina/Buenos_Aires" }).format(new Date());
}

/** "2026-12-02" menos 6 días → "2026-11-26". */
export function restarDias(fecha: string, dias: number): string {
  const d = new Date(`${fecha}T12:00:00Z`);
  d.setUTCDate(d.getUTCDate() - dias);
  return d.toISOString().slice(0, 10);
}

export function primeroDelMes(fecha: string): string {
  return `${fecha.slice(0, 8)}01`;
}

/** Los nombres que se entienden, para las fuentes conocidas. Las demás (códigos QR, otros sitios) van tal cual. */
const NOMBRES: Record<string, string> = {
  google: "Google",
  bing: "Bing",
  duckduckgo: "DuckDuckGo",
  yahoo: "Yahoo",
  instagram: "Instagram",
  ig: "Instagram (bio)",
  facebook: "Facebook",
  wa: "WhatsApp",
  youtube: "YouTube",
  tiktok: "TikTok",
  twitter: "X / Twitter",
  linkedin: "LinkedIn",
  mercadolibre: "Mercado Libre",
  directo: "Directo",
  "otro-sitio": "Otros sitios",
};

export function nombreDeFuente(fuente: string): string {
  return NOMBRES[fuente] ?? fuente;
}

/** Menos llegadas que esto: el porcentaje todavía no dice mucho. */
export const POCOS_DATOS = 10;

/** El link completo de un código: https://ramreparaciones.com.ar/q/sticker */
export function urlDeCodigo(codigo: string): string {
  return `${URL_TIENDA.replace(/\/$/, "")}/q/${codigo}`;
}

/**
 * Lo que se escribió como destino → la ruta que guarda el backend. Si se pega un link completo de la tienda
 * ("https://ramreparaciones.com.ar/productos?categoria=camaras"), queda "/productos?categoria=camaras".
 * Un link de otro sitio se deja como está: el backend lo rechaza con su mensaje.
 */
export function rutaDeDestino(escrito: string): string {
  const valor = escrito.trim();
  if (!valor) return "/";
  try {
    const tienda = new URL(URL_TIENDA);
    const url = new URL(valor);
    if (url.hostname.replace(/^www\./, "") === tienda.hostname.replace(/^www\./, "")) return url.pathname + url.search + url.hash;
  } catch {
    /* no es un link completo */
  }
  return valor.startsWith("/") || valor.includes("://") ? valor : `/${valor}`;
}

/** Un chat de WhatsApp como destino de un QR: el número (solo dígitos, con 54 9) y el mensaje ya escrito. */
export type ChatDeWhatsApp = { numero: string; mensaje: string };

/** "https://wa.me/5493417847613?text=Hola" → { numero: "5493417847613", mensaje: "Hola" }. Otra cosa → null. */
export function chatDeWhatsApp(destino: string): ChatDeWhatsApp | null {
  try {
    const url = new URL(destino);
    if (url.protocol !== "https:") return null;
    if (url.hostname === "wa.me") return { numero: url.pathname.replace(/\D/g, ""), mensaje: url.searchParams.get("text") ?? "" };
    if (url.hostname === "api.whatsapp.com") {
      return { numero: (url.searchParams.get("phone") ?? "").replace(/\D/g, ""), mensaje: url.searchParams.get("text") ?? "" };
    }
  } catch {
    /* es una ruta de la tienda */
  }
  return null;
}

/**
 * El link de wa.me para un número y un mensaje. Acepta el número como lo escribiría cualquiera: "341 784-7613"
 * (de Rosario, le agrega 54 9) o completo "+54 9 341 784 7613".
 */
export function linkDeChat({ numero, mensaje }: ChatDeWhatsApp): string {
  let digitos = numero.replace(/\D/g, "").replace(/^0/, "");
  if (digitos.length === 10) digitos = `549${digitos}`;
  const texto = mensaje.trim();
  return `https://wa.me/${digitos}${texto ? `?text=${encodeURIComponent(texto)}` : ""}`;
}

/** "5493417847613" → "341 784-7613", para mostrarlo. */
export function numeroVisible(numero: string): string {
  const local = numero.replace(/^549/, "");
  return local.length === 10 ? `${local.slice(0, 3)} ${local.slice(3, 6)}-${local.slice(6)}` : numero;
}
