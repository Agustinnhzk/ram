/**
 * /q/{codigo}: los QR impresos y los links cortos (ADR-021). Estas URLs ya están impresas: no pueden cambiar.
 *
 * Cuenta el escaneo y manda (302) a donde diga el código, que se cambia desde el sistema sin reimprimir:
 * - una página de la tienda → con ?ref={codigo}&qr=1: el medidor toma el código como fuente de la visita y, por el
 *   qr=1, no la vuelve a contar (el escaneo ya se contó acá);
 * - un chat de WhatsApp (wa.me) → tal cual.
 *
 * Contar NUNCA frena ni rompe el redirect: el backend tiene 1,5 s; si no contesta se usa el último destino conocido
 * de ese código, y si no hay, el inicio. Un QR pegado en la calle nunca tiene que dar error.
 * Bots, vistas previas de links y pedidos HEAD van al mismo destino, pero no se cuentan.
 */

const BACKEND = process.env.BACKEND_URL ?? "http://localhost:8080";
const DOMINIO = process.env.TALLER_DOMINIO ?? "ram.localhost";
const CODIGO = /^[a-z0-9_-]{1,30}$/;
const ESPERA_MAXIMA_MS = 1500;

/** Robots, vistas previas (WhatsApp, Facebook...) y herramientas: van al destino, pero no suman. */
const BOT = /bot|crawl|spider|slurp|mediapartners|facebookexternalhit|facebookcatalog|whatsapp|telegram|discord|skype|preview|headless|lighthouse|pingdom|monitor|curl|wget|python|java\/|okhttp|httpclient|go-http|axios|node-fetch/i;

/** Último destino que dio el backend para cada código: el respaldo si un día no contesta. */
const conocidos = new Map<string, string>();

export async function GET(request: Request, { params }: { params: Promise<{ codigo: string }> }) {
  return redirigir(request, (await params).codigo, true);
}

/** HEAD: lo mandan algunos programas y vistas previas para ver a dónde lleva. Nunca cuenta. */
export async function HEAD(request: Request, { params }: { params: Promise<{ codigo: string }> }) {
  return redirigir(request, (await params).codigo, false);
}

async function redirigir(request: Request, crudo: string, puedeContar: boolean): Promise<Response> {
  let codigo: string;
  try {
    codigo = decodeURIComponent(crudo).trim().toLowerCase();
  } catch {
    return irA("/");
  }
  if (!CODIGO.test(codigo)) return irA("/");

  const agente = request.headers.get("user-agent") ?? "";
  const contar = puedeContar && agente !== "" && !BOT.test(agente);
  const segunElBackend = await pedirDestino(codigo, contar, request, agente);
  if (segunElBackend === null) return irA("/"); // el código no existe
  const destino = segunElBackend ?? conocidos.get(codigo);
  return irA(destino ? armarDestino(destino, codigo) : "/");
}

/** El destino según el backend; null = el código no existe; undefined = el backend no contestó. */
async function pedirDestino(codigo: string, contar: boolean, request: Request, agente: string): Promise<string | null | undefined> {
  try {
    const respuesta = await fetch(`${BACKEND}/api/publico/trafico/qr/${codigo}`, {
      // POST cuenta el escaneo; GET solo pregunta a dónde lleva.
      method: contar ? "POST" : "GET",
      cache: "no-store",
      signal: AbortSignal.timeout(ESPERA_MAXIMA_MS),
      headers: {
        Accept: "application/json",
        "X-Forwarded-Host": DOMINIO,
        "X-Forwarded-Proto": "https",
        // La IP real (la pone Caddy) y el navegador: para el límite por IP y para no contar dos veces el mismo
        // escaneo. El backend no los guarda en ningún lado.
        "X-Forwarded-For": ipDelCliente(request),
        "User-Agent": agente,
      },
    });
    if (respuesta.status === 404) {
      conocidos.delete(codigo);
      return null;
    }
    if (!respuesta.ok) return undefined;
    const { destino } = (await respuesta.json()) as { destino?: unknown };
    if (typeof destino !== "string") return undefined;
    conocidos.set(codigo, destino);
    return destino;
  } catch {
    return undefined; // tardó demasiado o está caído: sigue con el respaldo
  }
}

function ipDelCliente(request: Request): string {
  return request.headers.get("x-forwarded-for")?.split(",")[0]?.trim() || "127.0.0.1";
}

/** Página de la tienda → con ?ref=codigo&qr=1. WhatsApp → tal cual. Cualquier otra cosa → inicio. */
function armarDestino(destino: string, codigo: string): string {
  if (esWhatsApp(destino)) return destino;
  if (!destino.startsWith("/") || destino.startsWith("//")) return "/";
  const url = new URL(destino, "http://interno");
  url.searchParams.set("ref", codigo);
  url.searchParams.set("qr", "1");
  return url.pathname + url.search + url.hash;
}

function esWhatsApp(destino: string): boolean {
  try {
    const url = new URL(destino);
    return url.protocol === "https:" && (url.hostname === "wa.me" || url.hostname === "api.whatsapp.com");
  } catch {
    return false;
  }
}

/** 302 (no 301): el destino puede cambiar, el navegador no lo tiene que recordar. */
function irA(destino: string): Response {
  return new Response(null, {
    status: 302,
    headers: { Location: destino, "Cache-Control": "no-store", "X-Robots-Tag": "noindex" },
  });
}
