import type { Metadata } from "next";
import Link from "next/link";
import { DatosEstructurados } from "@/components/DatosEstructurados";
import { IconoCheck, IconoCodigo, IconoWhatsApp } from "@/components/Iconos";
import { TarjetaProyecto } from "@/components/TarjetaProyecto";
import { obtenerProyectos, obtenerTaller, type Proyecto, type Taller } from "@/lib/api";
import { DIFERENCIALES, PASOS, PREGUNTAS, SOLUCIONES, TECNOLOGIAS } from "@/lib/software";
import { urlCompleta } from "@/lib/sitio";
import { linkWhatsApp } from "@/lib/whatsapp";

const TITULO = "Desarrollo de software y diseño web en Rosario";
const DESCRIPCION =
  "Diseño web, tiendas online, sistemas de gestión, puntos de venta con lector de códigos, turnos online y apps a medida. Desarrollo de software en Rosario para todo el país.";

export const metadata: Metadata = {
  title: TITULO,
  description: DESCRIPCION,
  alternates: { canonical: "/desarrollo-de-software" },
  openGraph: {
    title: TITULO,
    description: DESCRIPCION,
    url: "/desarrollo-de-software",
    siteName: "R.A.M. Seguridad y Tecnología",
    locale: "es_AR",
    type: "website",
    images: ["/marca/logo.png"],
  },
};

/**
 * /desarrollo-de-software (ADR-022): qué software hacemos, cómo trabajamos y los proyectos (que se cargan desde
 * el sistema, como los trabajos realizados). Estructura de las páginas de estudios de desarrollo: propuesta,
 * soluciones, casos, proceso, diferenciales, tecnologías, preguntas y contacto.
 */
export default async function Pagina() {
  const [taller, proyectos] = await Promise.all([obtenerTaller(), obtenerProyectos()]);
  const consulta = linkWhatsApp(taller.whatsapp, "Hola, quería consultar por un desarrollo de software.");

  return (
    <main>
      <DatosEstructurados datos={datosDeLaPagina(taller, proyectos)} />

      {/* ─── Portada ─────────────────────────────────────────────────────────────── */}
      <section className="relative overflow-hidden border-b border-borde">
        <div aria-hidden className="pointer-events-none absolute inset-0 bg-[radial-gradient(60rem_30rem_at_80%_-10%,rgb(212_175_55/0.14),transparent)]" />
        <div className="relative mx-auto max-w-6xl px-4 py-16 sm:px-6 sm:py-24">
          <p className="inline-flex items-center gap-2 rounded-full border border-oro/40 px-3 py-1 text-sm text-oro-claro">
            <IconoCodigo className="size-4" />
            Desarrollo de software · {taller.ciudad}
          </p>
          <h1 className="mt-6 max-w-4xl text-5xl leading-[1.05] text-principal sm:text-6xl lg:text-7xl">
            Software a medida para que tu negocio <span className="texto-metalico">trabaje mejor</span>
          </h1>
          <p className="mt-6 max-w-2xl text-lg text-suave">
            Diseñamos sitios web y desarrollamos sistemas, tiendas online, puntos de venta y apps. Desde la primera charla hasta que queda
            funcionando, y después también.
          </p>
          <div className="mt-8 flex flex-wrap items-center gap-3">
            <a href={consulta} className="inline-flex items-center gap-2 rounded-full bg-whatsapp px-6 py-3 font-semibold text-negro hover:brightness-110">
              <IconoWhatsApp className="size-5" />
              Contanos tu idea
            </a>
            <a
              href={proyectos.length > 0 ? "#proyectos" : "#soluciones"}
              className="rounded-full border border-borde px-6 py-3 font-semibold text-principal hover:border-oro hover:text-oro-claro"
            >
              {proyectos.length > 0 ? "Ver proyectos" : "Ver qué hacemos"}
            </a>
          </div>
          <ul className="mt-10 flex flex-wrap gap-x-6 gap-y-2 text-sm text-suave">
            {["Presupuesto sin cargo", "Hablás con quien programa", "Soporte después de entregar"].map((v) => (
              <li key={v} className="inline-flex items-center gap-2">
                <IconoCheck className="size-4 text-oro" />
                {v}
              </li>
            ))}
          </ul>
        </div>
      </section>

      <div className="mx-auto max-w-6xl px-4 sm:px-6">
        {/* ─── Soluciones ─────────────────────────────────────────────────────────── */}
        <section id="soluciones" aria-labelledby="titulo-soluciones" className="scroll-mt-32 py-16 sm:py-20">
          <Encabezado
            id="titulo-soluciones"
            antetitulo="Qué hacemos"
            titulo="Soluciones para cada etapa de tu negocio"
            texto="Desde una página para que te encuentren hasta el sistema con el que manejás todo el día a día."
          />
          <div className="mt-10 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {SOLUCIONES.map(({ id, titulo, texto, incluye, Icono }) => (
              <article key={id} id={id} className="scroll-mt-32 rounded-xl border border-borde bg-superficie p-6 transition-colors hover:border-oro/50">
                <span className="grid size-11 place-items-center rounded-lg border border-oro/40 bg-fondo">
                  <Icono className="size-6 text-oro" />
                </span>
                <h3 className="mt-4 text-2xl text-principal">{titulo}</h3>
                <p className="mt-2 text-suave">{texto}</p>
                <ul className="mt-4 space-y-1.5 text-sm">
                  {incluye.map((i) => (
                    <li key={i} className="flex gap-2 text-principal">
                      <IconoCheck className="mt-0.5 size-4 shrink-0 text-oro" />
                      {i}
                    </li>
                  ))}
                </ul>
              </article>
            ))}
          </div>
        </section>

        {/* ─── Proyectos (desde el sistema) ───────────────────────────────────────── */}
        {proyectos.length > 0 && (
          <section id="proyectos" aria-labelledby="titulo-proyectos" className="scroll-mt-32 border-t border-borde py-16 sm:py-20">
            <Encabezado
              id="titulo-proyectos"
              antetitulo="Proyectos"
              titulo="Algunos de nuestros trabajos"
              texto="Qué necesitaba cada cliente y cómo lo resolvimos."
            />
            <div className="mt-10 grid gap-4 sm:grid-cols-2 sm:gap-6 lg:grid-cols-3">
              {proyectos.map((p) => (
                <TarjetaProyecto key={p.slug} proyecto={p} />
              ))}
            </div>
          </section>
        )}

        {/* ─── Hecho en casa ──────────────────────────────────────────────────────── */}
        <section aria-labelledby="titulo-casa" className="border-t border-borde py-16 sm:py-20">
          <div className="grid gap-8 rounded-2xl border border-oro/40 bg-superficie p-8 sm:p-10 lg:grid-cols-[1.2fr_1fr] lg:items-center">
            <div>
              <p className="text-sm tracking-wide text-oro uppercase">Hecho en casa</p>
              <h2 id="titulo-casa" className="mt-2 text-3xl text-principal sm:text-4xl">
                Esta misma web es un ejemplo
              </h2>
              <p className="mt-3 text-suave">
                La tienda que estás mirando, el seguimiento de reparaciones en línea y el sistema de gestión con el que trabajamos todos los
                días los desarrollamos nosotros, de punta a punta.
              </p>
            </div>
            <ul className="grid gap-3 text-sm sm:grid-cols-2 lg:grid-cols-1">
              {[
                "Tienda online con stock y pedidos",
                "Armado de PC con compatibilidad automática",
                "Seguimiento de reparaciones para cada cliente",
                "Sistema de gestión: clientes, stock y órdenes",
              ].map((c) => (
                <li key={c} className="flex gap-2 text-principal">
                  <IconoCheck className="mt-0.5 size-4 shrink-0 text-oro" />
                  {c}
                </li>
              ))}
            </ul>
          </div>
        </section>

        {/* ─── Cómo trabajamos ────────────────────────────────────────────────────── */}
        <section aria-labelledby="titulo-proceso" className="border-t border-borde py-16 sm:py-20">
          <Encabezado id="titulo-proceso" antetitulo="Cómo trabajamos" titulo="Un proceso claro, sin sorpresas" />
          <ol className="mt-10 grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
            {PASOS.map((paso, i) => (
              <li key={paso.titulo} className="rounded-xl border border-borde p-5">
                <span className="font-display text-4xl font-extrabold text-oro/70 italic">{String(i + 1).padStart(2, "0")}</span>
                <h3 className="mt-2 font-sans text-lg font-semibold text-principal not-italic">{paso.titulo}</h3>
                <p className="mt-1 text-sm text-suave">{paso.texto}</p>
              </li>
            ))}
          </ol>
        </section>

        {/* ─── Por qué ────────────────────────────────────────────────────────────── */}
        <section aria-labelledby="titulo-por-que" className="border-t border-borde py-16 sm:py-20">
          <Encabezado id="titulo-por-que" antetitulo="Por qué elegirnos" titulo="Lo que nos diferencia" />
          <dl className="mt-10 grid gap-x-8 gap-y-8 sm:grid-cols-2 lg:grid-cols-3">
            {DIFERENCIALES.map((d) => (
              <div key={d.titulo} className="border-l-2 border-oro/60 pl-4">
                <dt className="font-display text-xl font-bold text-principal italic">{d.titulo}</dt>
                <dd className="mt-1 text-suave">{d.texto}</dd>
              </div>
            ))}
          </dl>

          <div className="mt-14">
            <h3 className="font-sans text-base font-semibold text-principal not-italic">Tecnologías con las que trabajamos</h3>
            <ul className="mt-3 flex flex-wrap gap-2">
              {TECNOLOGIAS.map((t) => (
                <li key={t} className="rounded-md border border-borde bg-superficie px-3 py-1.5 text-sm text-principal">
                  {t}
                </li>
              ))}
            </ul>
          </div>
        </section>

        {/* ─── Preguntas ──────────────────────────────────────────────────────────── */}
        <section aria-labelledby="titulo-preguntas" className="border-t border-borde py-16 sm:py-20">
          <Encabezado id="titulo-preguntas" antetitulo="Preguntas frecuentes" titulo="Lo que más nos consultan" />
          <div className="mt-8 divide-y divide-borde rounded-xl border border-borde">
            {PREGUNTAS.map((p) => (
              <details key={p.pregunta} className="group px-5 py-4 open:bg-superficie">
                <summary className="flex cursor-pointer list-none items-center justify-between gap-4 font-semibold text-principal">
                  {p.pregunta}
                  <span aria-hidden className="text-2xl leading-none text-oro transition-transform group-open:rotate-45">
                    +
                  </span>
                </summary>
                <p className="mt-2 text-suave">{p.respuesta}</p>
              </details>
            ))}
          </div>
        </section>

        {/* ─── Cierre ─────────────────────────────────────────────────────────────── */}
        <section className="mb-16 rounded-2xl border border-oro/50 bg-superficie px-6 py-12 text-center sm:px-10">
          <h2 className="text-3xl text-principal sm:text-4xl">¿Tenés un proyecto en mente?</h2>
          <p className="mx-auto mt-3 max-w-prose text-suave">
            Contanos qué necesitás, aunque sea una idea suelta. Te respondemos por WhatsApp y armamos una propuesta sin cargo.
          </p>
          <a href={consulta} className="mt-6 inline-flex items-center gap-2 rounded-full bg-whatsapp px-6 py-3 font-semibold text-negro hover:brightness-110">
            <IconoWhatsApp className="size-5" />
            Escribinos por WhatsApp
          </a>
          <p className="mt-4 text-sm text-suave">
            ¿Buscás reparaciones o instalaciones?{" "}
            <Link href="/servicios" className="text-oro underline underline-offset-4 hover:text-oro-claro">
              Mirá los servicios técnicos
            </Link>
          </p>
        </section>
      </div>
    </main>
  );
}

function Encabezado({ id, antetitulo, titulo, texto }: { id: string; antetitulo: string; titulo: string; texto?: string }) {
  return (
    <div className="max-w-3xl">
      <p className="text-sm tracking-wide text-oro uppercase">{antetitulo}</p>
      <h2 id={id} className="mt-2 text-4xl text-principal sm:text-5xl">
        {titulo}
      </h2>
      {texto && <p className="mt-3 text-lg text-suave">{texto}</p>}
    </div>
  );
}

/**
 * Para Google: el servicio (con su catálogo de soluciones y quién lo da), las preguntas frecuentes y, si hay,
 * la lista de proyectos. Todo lo que se dice acá también está escrito en la página.
 */
function datosDeLaPagina(taller: Taller, proyectos: Proyecto[]) {
  const url = urlCompleta("/desarrollo-de-software");
  const negocio = { "@type": "LocalBusiness", "@id": urlCompleta("/#negocio"), name: taller.nombreCompleto, url: urlCompleta("/") };
  return {
    "@context": "https://schema.org",
    "@graph": [
      {
        "@type": "Service",
        "@id": `${url}#servicio`,
        name: "Desarrollo de software y diseño web",
        serviceType: "Desarrollo de software",
        description: DESCRIPCION,
        url,
        provider: negocio,
        areaServed: [{ "@type": "City", name: taller.ciudad }, { "@type": "Country", name: "Argentina" }],
        hasOfferCatalog: {
          "@type": "OfferCatalog",
          name: "Soluciones de software",
          itemListElement: SOLUCIONES.map((s) => ({
            "@type": "Offer",
            itemOffered: { "@type": "Service", name: s.titulo, description: s.texto, url: `${url}#${s.id}` },
          })),
        },
      },
      {
        "@type": "FAQPage",
        "@id": `${url}#preguntas`,
        mainEntity: PREGUNTAS.map((p) => ({ "@type": "Question", name: p.pregunta, acceptedAnswer: { "@type": "Answer", text: p.respuesta } })),
      },
      ...(proyectos.length > 0
        ? [
            {
              "@type": "ItemList",
              "@id": `${url}#proyectos`,
              name: "Proyectos de software",
              itemListElement: proyectos.map((p, i) => ({
                "@type": "ListItem",
                position: i + 1,
                url: urlCompleta(`/desarrollo-de-software/${p.slug}`),
                name: p.titulo,
              })),
            },
          ]
        : []),
    ],
  };
}
