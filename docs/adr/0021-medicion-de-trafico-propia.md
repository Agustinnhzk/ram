# ADR-021: Medición de tráfico propia, y QR con links cortos

- **Estado:** Aceptada
- **Fecha:** 2026-12-02

## Contexto

RAM empieza a moverse en Google, Instagram, WhatsApp y con QR impresos, y quiere saber qué canal trae gente y cuál
termina en una consulta por WhatsApp (que es donde se cierran las ventas). Google Analytics lo resuelve, pero pone
cookies de terceros, obliga a mostrar un aviso de cookies, manda los datos de cada visita a Google y suma un script
pesado. Para lo que se necesita (contar por fuente) es demasiado.

## Decisión

**La tienda mide sola**, contra su propio backend. Un evento es solo `{tipo, fuente, página, hora}`:
sin IP, sin user agent, sin cookies, sin identificador de la persona.

- **Tipos:** `VISITA` (una por sesión del navegador, no por página), `ESCANEO_QR` y `CLIC_WHATSAPP`.
- **La fuente se decide una vez por sesión** (`sessionStorage`, se borra al cerrar la pestaña), en este orden:
  `?ref=` o `?utm_source=` → el sitio de donde vino (google, instagram, facebook...) → "directo". Los parámetros
  propios (`ref`, `qr`) se sacan de la dirección para que un link copiado no arrastre la fuente. Lógica en
  `web/src/lib/trafico.ts`; el componente es `MedidorDeTrafico`.
- **Clics a WhatsApp:** se escuchan todos los links a `wa.me` / `api.whatsapp.com` de la página (no hace falta
  marcar cada botón) y salen con `sendBeacon`, que llega aunque se abra la app de WhatsApp.
- **QR y links cortos:** `/q/{codigo}` (ruta de Next). Esas URLs ya están impresas: no cambian nunca; lo que cambia,
  desde el sistema, es a dónde llevan. Dos destinos posibles, nada más:
  - una página de la tienda → 302 a `destino?ref={codigo}&qr=1`. El `qr=1` le avisa al medidor que el escaneo ya se
    contó, así la visita no se cuenta dos veces;
  - un chat de WhatsApp (`https://wa.me/...` o `api.whatsapp.com`) → 302 directo. Ese escaneo cuenta también como
    clic de WhatsApp: la persona cae en el chat (sin esto, el folleto aparecería con 0 % de conversión).
  Cualquier otro sitio se rechaza: `/q/` no puede ser una redirección abierta que disfrace links truchos con el
  dominio del taller.
- **El redirect nunca se frena:** el backend tiene 1,5 s; si no contesta, `/q` usa el último destino que conoce de ese
  código, y si no lo conoce, el inicio. Código inexistente → inicio. Un QR en la calle nunca da error.
- **Lo que no cuenta:** bots y vistas previas de links (por user agent, en la tienda y otra vez en el backend),
  pedidos `HEAD` (van al destino sin contar, con `GET /api/publico/trafico/qr/{codigo}`) y el mismo escaneo repetido:
  la misma persona con el mismo código dentro de 10 minutos cuenta una vez (`EscaneosRepetidos`). Para eso se
  recuerda una huella SHA-256 de IP + navegador + código + una sal al azar que vive en memoria y cambia cada día:
  la IP no se guarda en ningún lado.
- **Links compartidos por WhatsApp** (el de "Quiero la instalación" y el de Armá tu PC) llevan `?ref=wa`. El sitemap,
  robots y los datos para Google siguen sin parámetros (`urlCompleta`), y las páginas tienen URL canónica.
- **Protección de los números:** los endpoints públicos no piden CSRF (son anónimos y `sendBeacon` no puede mandar
  el token); los protegen la validación (fuente `[a-z0-9_-]`, página que empieza con `/`) y un límite de 60 eventos
  por minuto por IP en memoria (la IP no se guarda).
- **Códigos de RAM** (V20, los que ya están impresos o diseñados): `blanco` (folleto B/N → WhatsApp con el mensaje
  escrito), `mostrador`, `st-alarma`, `st-promo`, `ig` y `wa` (al inicio).
- **Reporte** (solo el dueño): por fuente y rango de días de Argentina, visitas, escaneos, clics y conversión
  (clics / (visitas + escaneos)). Verde = por encima del promedio, dorado = por debajo, gris = menos de 10 llegadas.

## Consecuencias

- Sin aviso de cookies ni scripts de terceros; los datos quedan en la base de RAM.
- Es una medición aproximada: los bloqueadores no afectan (es el mismo dominio), pero algunas apps no mandan de dónde
  viene la gente y esas visitas caen en "directo". Por eso conviene usar `?ref=` y `/q/` en todo lo que se publica.
- No mide qué se busca en Google: para eso está Search Console, que no pone nada en la tienda.
- La tabla `eventos_de_trafico` crece de a una fila por visita; con el índice por (taller, fecha) alcanza por años.
  Si algún día pesa, se agrega por día y se borra el detalle viejo.
