import { IconoEstrella } from "@/components/Iconos";
import type { Resena, Taller } from "@/lib/api";

const CANTIDAD = 6;

/** "2026-11-20" → "noviembre de 2026". Se arma a mano (sin zona horaria) para que no se corra un día. */
function mesYAnio(fecha: string): string {
  const meses = ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"];
  const [anio, mes] = fecha.split("-");
  return `${meses[Number(mes) - 1] ?? ""} de ${anio}`;
}

/**
 * "Lo que dicen nuestros clientes": las últimas reseñas publicadas desde el sistema (ADR-019).
 * Sin reseñas no se muestra nada (un bloque vacío hace parecer el negocio nuevo).
 *
 * No se declaran como datos estructurados para Google: Google no muestra estrellas que un negocio publica
 * sobre sí mismo en su propia web. Las estrellas en Google salen del Perfil de Empresa.
 */
export function SeccionResenas({ resenas, taller }: { resenas: Resena[]; taller: Taller }) {
  if (resenas.length === 0) return null;

  return (
    <section className="mx-auto mt-20 max-w-6xl px-4 sm:px-6" aria-labelledby="titulo-resenas">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <h2 id="titulo-resenas" className="text-3xl text-principal">
          Lo que dicen nuestros clientes
        </h2>
        {taller.resenaGoogle && (
          <a
            href={taller.resenaGoogle.enlace}
            target="_blank"
            rel="noopener noreferrer"
            className="font-semibold text-oro underline decoration-oro/40 underline-offset-4 hover:text-oro-claro"
          >
            Dejanos tu reseña en Google
          </a>
        )}
      </div>

      <ul className="mt-6 grid gap-4 sm:grid-cols-2 sm:gap-6 lg:grid-cols-3">
        {resenas.slice(0, CANTIDAD).map((r) => (
          <li key={`${r.autor}-${r.fecha}-${r.texto.slice(0, 20)}`}>
            <figure className="flex h-full flex-col rounded-xl border border-borde bg-superficie p-6">
              <p className="flex gap-0.5 text-oro" role="img" aria-label={`${r.estrellas} de 5 estrellas`}>
                {Array.from({ length: 5 }, (_, i) => (
                  <IconoEstrella key={i} className="size-5" vacia={i >= r.estrellas} />
                ))}
              </p>
              <blockquote className="mt-4 line-clamp-6 text-principal">“{r.texto}”</blockquote>
              <figcaption className="mt-auto pt-5 text-sm">
                <span className="font-semibold text-principal">{r.autor}</span>
                <span className="text-suave"> · {mesYAnio(r.fecha)}</span>
              </figcaption>
            </figure>
          </li>
        ))}
      </ul>
    </section>
  );
}
