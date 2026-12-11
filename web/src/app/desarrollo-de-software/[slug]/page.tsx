import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { DatosEstructurados } from "@/components/DatosEstructurados";
import { GaleriaDeFotos } from "@/components/GaleriaDeFotos";
import { IconoWhatsApp } from "@/components/Iconos";
import { TarjetaProyecto } from "@/components/TarjetaProyecto";
import { VideoDelTrabajo } from "@/components/VideoDelTrabajo";
import { obtenerOtrosProyectos, obtenerProyecto, obtenerSlugsDeProyectos, obtenerTaller, type Proyecto } from "@/lib/api";
import { dominioDe, NOMBRE_DEL_PROYECTO } from "@/lib/software";
import { urlCompleta } from "@/lib/sitio";
import { mesDelTrabajo } from "@/lib/trabajos";
import { videoIncrustable } from "@/lib/video";
import { linkWhatsApp } from "@/lib/whatsapp";

/** Como los trabajos: cada proyecto publicado se arma de antemano, y uno nuevo en su primera visita. */
export async function generateStaticParams() {
  const slugs = await obtenerSlugsDeProyectos();
  return slugs.map((slug) => ({ slug }));
}

export async function generateMetadata({ params }: PageProps<"/desarrollo-de-software/[slug]">): Promise<Metadata> {
  const { slug } = await params;
  const proyecto = await obtenerProyecto(slug);
  if (!proyecto) return { title: "Proyecto no encontrado" };

  return {
    title: `${proyecto.titulo} · ${NOMBRE_DEL_PROYECTO[proyecto.tipo]}`,
    description: recortar(proyecto.resumen, 160),
    alternates: { canonical: `/desarrollo-de-software/${proyecto.slug}` },
    openGraph: {
      title: proyecto.titulo,
      description: recortar(proyecto.resumen, 160),
      url: `/desarrollo-de-software/${proyecto.slug}`,
      siteName: "R.A.M. Seguridad y Tecnología",
      locale: "es_AR",
      type: "article",
      images: proyecto.imagen ? [proyecto.imagen] : ["/marca/logo.png"],
    },
  };
}

/** /desarrollo-de-software/[slug] — un proyecto: qué necesitaba el cliente, qué se hizo, con qué, fotos, video y el sitio. */
export default async function Pagina({ params }: PageProps<"/desarrollo-de-software/[slug]">) {
  const { slug } = await params;
  const proyecto = await obtenerProyecto(slug);
  if (!proyecto) notFound();

  const [taller, otros] = await Promise.all([obtenerTaller(), obtenerOtrosProyectos(proyecto)]);
  const video = videoIncrustable(proyecto.video);
  const tieneMedia = proyecto.imagenes.length > 0 || video !== null;

  return (
    <main className="mx-auto max-w-6xl px-4 py-10 sm:px-6 sm:py-14">
      <DatosEstructurados datos={datosDelProyecto(proyecto, taller.nombreCompleto)} />
      <nav aria-label="Estás en" className="text-sm text-suave">
        <ol className="flex flex-wrap items-center gap-x-2 gap-y-1">
          <li>
            <Link href="/desarrollo-de-software" className="hover:text-oro-claro">
              Desarrollo de software
            </Link>
          </li>
          <li aria-hidden>/</li>
          <li aria-current="page" className="text-principal">
            {proyecto.titulo}
          </li>
        </ol>
      </nav>

      <header className="mt-6 max-w-4xl">
        <p className="text-sm tracking-wide text-oro uppercase">{NOMBRE_DEL_PROYECTO[proyecto.tipo]}</p>
        <h1 className="mt-1 text-4xl text-principal sm:text-5xl">{proyecto.titulo}</h1>
        <p className="mt-3 text-lg text-suave">{proyecto.resumen}</p>
        <ul className="mt-4 flex flex-wrap gap-2 text-sm">
          {proyecto.cliente && <li className="rounded-full border border-oro/60 px-3 py-1 text-oro-claro">{proyecto.cliente}</li>}
          <li className="rounded-full border border-borde px-3 py-1 text-suave">{mesDelTrabajo(proyecto.fecha)}</li>
        </ul>
        {proyecto.enlace && (
          <a
            href={proyecto.enlace}
            target="_blank"
            rel="noopener"
            className="mt-5 inline-flex items-center gap-2 rounded-full border border-oro px-5 py-2.5 font-semibold text-oro-claro hover:bg-oro hover:text-negro"
          >
            Ver el sitio: {dominioDe(proyecto.enlace)}
            <span aria-hidden>↗</span>
          </a>
        )}
      </header>

      <div className={`mt-10 grid gap-8 ${tieneMedia ? "md:grid-cols-2 md:gap-12" : ""}`}>
        {tieneMedia && (
          <div className="space-y-6">
            {proyecto.imagenes.length > 0 && <GaleriaDeFotos imagenes={proyecto.imagenes} nombre={proyecto.titulo} />}
            {video && <VideoDelTrabajo video={video} titulo={proyecto.titulo} />}
          </div>
        )}

        <div className={tieneMedia ? "" : "max-w-3xl"}>
          <dl className="space-y-6">
            <Parte titulo="Lo que necesitaba" texto={proyecto.desafio} />
            <Parte titulo="Qué hicimos" texto={proyecto.solucion} />
            {proyecto.resultado && <Parte titulo="El resultado" texto={proyecto.resultado} />}
          </dl>

          {proyecto.tecnologias.length > 0 && (
            <div className="mt-8">
              <h2 className="font-sans text-base font-semibold text-principal not-italic">Tecnologías</h2>
              <ul className="mt-2 flex flex-wrap gap-2">
                {proyecto.tecnologias.map((t) => (
                  <li key={t} className="rounded-md border border-borde bg-superficie px-3 py-1 text-sm text-principal">
                    {t}
                  </li>
                ))}
              </ul>
            </div>
          )}

          <div className="mt-8 border-t border-borde pt-6">
            <a
              href={linkWhatsApp(taller.whatsapp, `Hola, vi el proyecto "${proyecto.titulo}" en la web y necesito algo parecido.`)}
              className="inline-flex items-center gap-2 rounded-full bg-whatsapp px-6 py-3 font-semibold text-negro hover:brightness-110"
            >
              <IconoWhatsApp className="size-5" />
              Quiero algo parecido
            </a>
            <Link
              href="/desarrollo-de-software#soluciones"
              className="mt-4 block text-sm font-semibold text-oro underline underline-offset-4 hover:text-oro-claro"
            >
              Ver todo lo que desarrollamos
            </Link>
          </div>
        </div>
      </div>

      {otros.length > 0 && (
        <section aria-labelledby="otros" className="mt-16">
          <div className="flex flex-wrap items-end justify-between gap-3">
            <h2 id="otros" className="text-3xl text-principal">
              Otros proyectos
            </h2>
            <Link
              href="/desarrollo-de-software#proyectos"
              className="font-semibold text-oro underline decoration-oro/40 underline-offset-4 hover:text-oro-claro"
            >
              Ver todos
            </Link>
          </div>
          <div className="mt-6 grid gap-4 sm:grid-cols-2 sm:gap-6 lg:grid-cols-3">
            {otros.map((p) => (
              <TarjetaProyecto key={p.slug} proyecto={p} />
            ))}
          </div>
        </section>
      )}
    </main>
  );
}

function Parte({ titulo, texto }: { titulo: string; texto: string }) {
  return (
    <div>
      <dt className="font-display text-xl font-bold text-principal italic">{titulo}</dt>
      <dd className="mt-1 whitespace-pre-line text-suave">{texto}</dd>
    </div>
  );
}

function recortar(texto: string, largo: number): string {
  const limpio = texto.replace(/\s+/g, " ").trim();
  return limpio.length <= largo ? limpio : `${limpio.slice(0, largo - 1).replace(/\s+\S*$/, "")}…`;
}

/** Para Google: un trabajo creativo de este negocio (schema.org CreativeWork), con fotos, tecnologías y el sitio. */
function datosDelProyecto(proyecto: Proyecto, negocio: string) {
  return {
    "@context": "https://schema.org",
    "@type": "CreativeWork",
    name: proyecto.titulo,
    headline: proyecto.titulo,
    description: recortar(proyecto.resumen, 200),
    genre: NOMBRE_DEL_PROYECTO[proyecto.tipo],
    dateCreated: proyecto.fecha,
    url: urlCompleta(`/desarrollo-de-software/${proyecto.slug}`),
    image: proyecto.imagenes.map((imagen) => urlCompleta(imagen)),
    creator: { "@type": "Organization", name: negocio, url: urlCompleta("/") },
    ...(proyecto.tecnologias.length > 0 && { keywords: proyecto.tecnologias.join(", ") }),
    ...(proyecto.enlace && { sameAs: proyecto.enlace }),
    ...(proyecto.video && { video: { "@type": "VideoObject", name: proyecto.titulo, url: proyecto.video } }),
  };
}
