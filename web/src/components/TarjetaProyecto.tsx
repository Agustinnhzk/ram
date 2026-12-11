import Image from "next/image";
import Link from "next/link";
import type { Proyecto } from "@/lib/api";
import { esImagenDeLaApi } from "@/lib/imagenes";
import { ICONO_DEL_PROYECTO, NOMBRE_DEL_PROYECTO } from "@/lib/software";

/** Un proyecto de software en el listado. Toda la tarjeta lleva al caso (como TarjetaTrabajo). */
export function TarjetaProyecto({ proyecto }: { proyecto: Proyecto }) {
  const Icono = ICONO_DEL_PROYECTO[proyecto.tipo];

  return (
    <article className="group relative flex flex-col overflow-hidden rounded-xl border border-borde bg-superficie transition-colors hover:border-oro/60">
      <div className="relative overflow-hidden">
        {proyecto.miniatura ? (
          <Image
            src={proyecto.miniatura}
            alt=""
            width={600}
            height={375}
            unoptimized={esImagenDeLaApi(proyecto.miniatura)}
            sizes="(min-width: 1024px) 33vw, (min-width: 640px) 50vw, 100vw"
            className="aspect-[16/10] h-auto w-full bg-fondo object-cover object-top transition-transform duration-300 group-hover:scale-[1.03]"
          />
        ) : (
          <div className="grid aspect-[16/10] place-items-center bg-fondo">
            <Icono className="size-16 text-oro/40" />
          </div>
        )}
        {proyecto.video && (
          <span className="absolute top-3 right-3 inline-flex items-center gap-1 rounded-full bg-negro/80 px-2.5 py-0.5 text-xs text-[#f7d684]">
            <svg viewBox="0 0 24 24" className="size-3" fill="currentColor" aria-hidden>
              <path d="M8 5.5v13a1 1 0 0 0 1.5.9l10.5-6.5a1 1 0 0 0 0-1.7L9.5 4.6A1 1 0 0 0 8 5.5Z" />
            </svg>
            Video
          </span>
        )}
      </div>

      <div className="flex flex-1 flex-col p-4">
        <p className="text-xs tracking-wide text-oro uppercase">{NOMBRE_DEL_PROYECTO[proyecto.tipo]}</p>
        <h3 className="mt-1 text-xl text-principal">
          <Link href={`/desarrollo-de-software/${proyecto.slug}`} className="after:absolute after:inset-0 group-hover:text-oro-claro">
            {proyecto.titulo}
          </Link>
        </h3>
        {proyecto.cliente && <p className="mt-0.5 text-sm text-oro-claro/90">{proyecto.cliente}</p>}
        <p className="mt-2 line-clamp-3 text-sm text-suave">{proyecto.resumen}</p>
        {proyecto.tecnologias.length > 0 && (
          <ul className="mt-auto flex flex-wrap gap-1.5 pt-4" aria-label="Tecnologías">
            {proyecto.tecnologias.slice(0, 4).map((t) => (
              <li key={t} className="rounded-md border border-borde px-2 py-0.5 text-xs text-suave">
                {t}
              </li>
            ))}
          </ul>
        )}
      </div>
    </article>
  );
}
