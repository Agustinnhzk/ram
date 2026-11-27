import Image from "next/image";
import { IconoEstrella } from "@/components/Iconos";
import type { Taller } from "@/lib/api";

/**
 * "Dejanos tu reseña en Google": el botón y el QR que lleva al mismo link.
 * El QR es para el que mira la página en la compu (o en el local, mostrándole la pantalla al cliente);
 * en el celular alcanza con el botón, así que ahí no se muestra.
 * Si el taller no cargó el link (resenaGoogle: null), no se muestra nada.
 */
export function PedirResena({ taller, className = "" }: { taller: Taller; className?: string }) {
  if (!taller.resenaGoogle) return null;
  const { enlace, qr } = taller.resenaGoogle;

  return (
    <section
      aria-labelledby="titulo-resena"
      className={`flex flex-col items-center gap-6 rounded-2xl border border-oro/40 bg-superficie px-6 py-8 text-center sm:flex-row sm:px-10 sm:text-left ${className}`}
    >
      <div className="flex-1">
        <p className="flex justify-center gap-1 text-oro sm:justify-start" aria-hidden>
          {Array.from({ length: 5 }, (_, i) => (
            <IconoEstrella key={i} className="size-5" />
          ))}
        </p>
        <h2 id="titulo-resena" className="mt-3 text-3xl text-principal">
          ¿Ya te atendimos?
        </h2>
        <p className="mt-2 max-w-md text-suave">
          Contanos cómo te fue: tu reseña en Google ayuda a que más gente de {taller.ciudad} nos conozca.
        </p>
        <a
          href={enlace}
          target="_blank"
          rel="noopener noreferrer"
          className="boton-oro mt-5 inline-block rounded-full px-6 py-3 font-semibold hover:brightness-110"
        >
          Dejar una reseña en Google
        </a>
      </div>
      {/* Fondo blanco siempre (también en modo oscuro): un QR claro sobre oscuro muchos celulares no lo leen. */}
      <figure className="hidden shrink-0 sm:block">
        <div className="rounded-xl bg-white p-3">
          <Image src={qr} alt="Código QR para dejar una reseña en Google" width={152} height={152} unoptimized />
        </div>
        <figcaption className="mt-2 text-center text-xs text-suave">Escaneá con el celular</figcaption>
      </figure>
    </section>
  );
}
