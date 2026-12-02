"use client";

import { useRef, useState } from "react";
import { IconoWhatsApp } from "@/components/Iconos";
import type { Cuestionario } from "@/lib/api";
import { formatearPrecio } from "@/lib/formato";
import { camarasDelNombre, mensajeDeInstalacion, preguntasDe, type Pregunta } from "@/lib/instalacion";
import { linkWhatsApp } from "@/lib/whatsapp";

type Props = {
  producto: string;
  /** El link completo del producto, para que se lo vea en el mensaje. */
  enlace: string;
  whatsapp: string;
  ciudad: string;
  cuestionario: Cuestionario;
  /** "Instalación desde $ X". null = no se muestra precio. */
  desde: number | null;
};

/**
 * "Quiero la instalación" (ADR-020): unas preguntas cortas y después WhatsApp con todo escrito, para que el taller
 * cotice en un mensaje en vez de preguntar de a una. Va en los productos de categorías que se instalan a domicilio.
 */
export function CotizarInstalacion({ producto, enlace, whatsapp, ciudad, cuestionario, desde }: Props) {
  const dialogo = useRef<HTMLDialogElement>(null);
  const preguntas = preguntasDe(cuestionario);
  // "Kit 4 cámaras": la cantidad ya viene contestada.
  const [respuestas, setRespuestas] = useState<Record<string, string>>(() => {
    const camaras = camarasDelNombre(producto);
    const iniciales: Record<string, string> = {};
    if (camaras) iniciales.camaras = String(camaras);
    return iniciales;
  });
  const responder = (id: string, valor: string) => setRespuestas((r) => ({ ...r, [id]: valor }));
  const mensaje = mensajeDeInstalacion(producto, enlace, preguntas, respuestas);

  return (
    <div className="mt-6 rounded-xl border border-oro/40 bg-superficie p-5">
      <p className="font-display text-xl font-bold italic text-principal">Instalación a domicilio</p>
      <p className="mt-1 text-sm text-suave">
        Lo instalamos en tu casa o negocio en {ciudad} y alrededores.
        {desde !== null && (
          <>
            {" "}
            <span className="font-semibold text-principal">Desde {formatearPrecio(desde)}</span>, según el lugar y el cableado.
          </>
        )}
      </p>
      <button
        type="button"
        onClick={() => dialogo.current?.showModal()}
        className="boton-oro mt-4 rounded-full px-6 py-3 font-semibold hover:brightness-110"
      >
        Quiero la instalación
      </button>

      <dialog
        ref={dialogo}
        aria-labelledby="titulo-instalacion"
        // Clic afuera del cuadro (en el fondo oscuro) = cerrar.
        onClick={(e) => e.target === dialogo.current && dialogo.current.close()}
        className="m-auto max-h-[90dvh] w-[calc(100%-2rem)] max-w-lg overflow-y-auto rounded-2xl border border-borde bg-fondo p-0 text-principal backdrop:bg-black/75"
      >
        <div className="p-6">
          <div className="flex items-start justify-between gap-4">
            <div>
              <h2 id="titulo-instalacion" className="text-2xl text-principal">
                Cotizá la instalación
              </h2>
              <p className="mt-1 text-sm text-suave">Contestá lo que sepas y te pasamos el precio por WhatsApp.</p>
            </div>
            <button
              type="button"
              onClick={() => dialogo.current?.close()}
              aria-label="Cerrar"
              className="rounded-full px-2 text-2xl leading-none text-suave hover:text-principal"
            >
              ×
            </button>
          </div>

          <div className="mt-6 space-y-6">
            {preguntas.map((p) => (
              <CampoDePregunta key={p.id} pregunta={p} valor={respuestas[p.id] ?? ""} alCambiar={(v) => responder(p.id, v)} />
            ))}
          </div>

          <a
            href={linkWhatsApp(whatsapp, mensaje)}
            target="_blank"
            rel="noopener noreferrer"
            onClick={() => dialogo.current?.close()}
            className="mt-8 flex items-center justify-center gap-2 rounded-full bg-whatsapp px-6 py-3 font-semibold text-negro hover:brightness-110"
          >
            <IconoWhatsApp className="size-5" />
            Pedir cotización por WhatsApp
          </a>
        </div>
      </dialog>
    </div>
  );
}

function CampoDePregunta({ pregunta: p, valor, alCambiar }: { pregunta: Pregunta; valor: string; alCambiar: (v: string) => void }) {
  const id = `instalacion-${p.id}`;
  if (p.tipo === "opciones") {
    return (
      <fieldset>
        <legend className="font-semibold">{p.texto}</legend>
        <div className="mt-2 flex flex-wrap gap-2">
          {p.opciones.map((opcion) => {
            const elegida = valor === opcion;
            return (
              <button
                key={opcion}
                type="button"
                aria-pressed={elegida}
                // Tocar la elegida otra vez la desmarca: no hay que contestar todo.
                onClick={() => alCambiar(elegida ? "" : opcion)}
                className={`rounded-full border px-4 py-2 text-sm transition-colors ${
                  elegida ? "border-oro bg-oro font-semibold text-negro" : "border-borde text-principal hover:border-oro"
                }`}
              >
                {opcion}
              </button>
            );
          })}
        </div>
      </fieldset>
    );
  }
  const estilo = "mt-2 block w-full rounded-lg border border-borde bg-superficie px-4 py-2.5 text-principal placeholder:text-suave focus:border-oro focus:outline-none";
  return (
    <div>
      <label htmlFor={id} className="block font-semibold">
        {p.texto}
      </label>
      {p.tipo === "numero" ? (
        <input id={id} type="number" inputMode="numeric" min={p.minimo} max={p.maximo} value={valor} onChange={(e) => alCambiar(e.target.value)} className={`${estilo} max-w-32`} />
      ) : p.largo === "largo" ? (
        <textarea id={id} rows={2} maxLength={300} placeholder={p.ejemplo} value={valor} onChange={(e) => alCambiar(e.target.value)} className={estilo} />
      ) : (
        <input id={id} maxLength={80} placeholder={p.ejemplo} value={valor} onChange={(e) => alCambiar(e.target.value)} className={estilo} />
      )}
    </div>
  );
}
