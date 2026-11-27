import { useState, type FormEvent } from "react";
import { useAccionesDeResenas, useResenas, type DatosDeResena, type Resena } from "../api/resenas";
import { useSesion } from "../api/sesion";
import { BotonBorrar } from "../componentes/BotonBorrar";
import { Campo, ESTILO_DE_CAMPO } from "../componentes/Campo";
import { useAvisar } from "../componentes/contextoDeAvisos";
import { Dialogo } from "../componentes/Dialogo";
import { IconoEstrella } from "../componentes/Iconos";
import { formatearDia } from "../utilidades/reparaciones";

/** Hoy en Argentina, como "2026-11-26" (para el campo de fecha). */
function hoy(): string {
  return new Intl.DateTimeFormat("en-CA", { timeZone: "America/Argentina/Buenos_Aires" }).format(new Date());
}

function Estrellas({ cantidad }: { cantidad: number }) {
  return (
    <span className="inline-flex gap-0.5 text-oro" role="img" aria-label={`${cantidad} de 5 estrellas`}>
      {Array.from({ length: 5 }, (_, i) => (
        <IconoEstrella key={i} className="size-4" relleno={i < cantidad} />
      ))}
    </span>
  );
}

/**
 * /resenas — lo que dicen los clientes, para el inicio de la tienda (ADR-019).
 * Se copian a mano las reseñas de Google y se elige cuáles se publican. La tienda muestra las 6 más nuevas.
 */
export function Resenas() {
  const { data: sesion } = useSesion();
  const esDueno = sesion?.rol === "DUENO";
  const { data: resenas, isPending } = useResenas();
  const [editando, setEditando] = useState<Resena | "nueva" | null>(null);
  const publicadas = resenas?.filter((r) => r.publicada).length ?? 0;

  return (
    <>
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="texto-metalico text-4xl sm:text-5xl">Reseñas</h1>
          <p className="mt-2 max-w-prose text-suave">
            Copiá acá las reseñas que te dejan en Google. Las publicadas aparecen en el inicio de la tienda (las 6 más nuevas).
          </p>
        </div>
        {esDueno && (
          <button type="button" onClick={() => setEditando("nueva")} className="boton-oro rounded-full px-5 py-2.5 font-semibold hover:brightness-110">
            + Nueva reseña
          </button>
        )}
      </div>

      {isPending && <div aria-hidden className="mt-6 h-64 animate-pulse rounded-xl bg-superficie" />}
      {resenas && resenas.length === 0 && (
        <p className="mt-6 rounded-xl border border-dashed border-borde px-6 py-12 text-center">
          Todavía no hay reseñas. Cuando un cliente te deje una en Google, cargala acá.
        </p>
      )}
      {resenas && resenas.length > 0 && (
        <>
          <p className="mt-6 text-sm text-suave">
            {publicadas === 1 ? "1 publicada" : `${publicadas} publicadas`} de {resenas.length}.
          </p>
          <ul className="mt-3 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            {resenas.map((r) => (
              <li key={r.id} className="flex flex-col rounded-xl border border-borde bg-superficie p-5">
                <div className="flex items-center justify-between gap-3">
                  <Estrellas cantidad={r.estrellas} />
                  <span
                    className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${r.publicada ? "bg-exito text-negro" : "bg-negro/80 text-suave"}`}
                  >
                    {r.publicada ? "Publicada" : "Oculta"}
                  </span>
                </div>
                <p className="mt-3 line-clamp-5 text-principal">“{r.texto}”</p>
                <div className="mt-auto flex items-end justify-between gap-3 pt-4 text-sm">
                  <p>
                    <span className="font-semibold">{r.autor}</span>
                    <span className="text-suave"> · {formatearDia(r.fecha)}</span>
                  </p>
                  {esDueno && (
                    <button type="button" onClick={() => setEditando(r)} className="text-oro underline underline-offset-4">
                      Editar
                    </button>
                  )}
                </div>
              </li>
            ))}
          </ul>
        </>
      )}

      {editando && <DialogoResena resena={editando === "nueva" ? null : editando} alCerrar={() => setEditando(null)} />}
    </>
  );
}

function DialogoResena({ resena, alCerrar }: { resena: Resena | null; alCerrar: () => void }) {
  const acciones = useAccionesDeResenas();
  const avisar = useAvisar();
  const [datos, setDatos] = useState<DatosDeResena>({
    autor: resena?.autor ?? "",
    estrellas: resena?.estrellas ?? 5,
    texto: resena?.texto ?? "",
    fecha: resena?.fecha ?? hoy(),
    publicada: resena?.publicada ?? true,
  });
  const ocupado = acciones.crear.isPending || acciones.editar.isPending;

  async function guardar(evento: FormEvent) {
    evento.preventDefault();
    try {
      if (resena) await acciones.editar.mutateAsync({ id: resena.id, datos });
      else await acciones.crear.mutateAsync(datos);
      avisar(resena ? "Reseña guardada" : "Reseña cargada");
      alCerrar();
    } catch (e) {
      avisar(e instanceof Error ? e.message : "No se pudo guardar", "error");
    }
  }

  return (
    <Dialogo abierto alCerrar={alCerrar} titulo={resena ? "Editar reseña" : "Nueva reseña"} ancho="max-w-lg">
      <form onSubmit={guardar} className="space-y-4">
        <Campo id="resena-autor" etiqueta="Quién la escribió" ayuda='Como aparece en Google. Mejor nombre e inicial: "Laura G."'>
          <input
            id="resena-autor"
            required
            maxLength={60}
            value={datos.autor}
            onChange={(e) => setDatos({ ...datos, autor: e.target.value })}
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <fieldset>
          <legend className="text-sm text-suave">Estrellas</legend>
          <div className="mt-1 flex gap-1">
            {[1, 2, 3, 4, 5].map((n) => (
              <button
                key={n}
                type="button"
                onClick={() => setDatos({ ...datos, estrellas: n })}
                aria-label={n === 1 ? "1 estrella" : `${n} estrellas`}
                aria-pressed={datos.estrellas === n}
                className="rounded p-1 text-oro hover:bg-superficie-alta"
              >
                <IconoEstrella className="size-7" relleno={n <= datos.estrellas} />
              </button>
            ))}
          </div>
        </fieldset>

        <Campo id="resena-texto" etiqueta="Lo que escribió">
          <textarea
            id="resena-texto"
            required
            maxLength={1000}
            rows={5}
            value={datos.texto}
            onChange={(e) => setDatos({ ...datos, texto: e.target.value })}
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <Campo id="resena-fecha" etiqueta="Cuándo la escribió">
          <input
            id="resena-fecha"
            type="date"
            required
            max={hoy()}
            value={datos.fecha}
            onChange={(e) => setDatos({ ...datos, fecha: e.target.value })}
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <label className="flex items-center gap-2 text-sm">
          <input type="checkbox" checked={datos.publicada} onChange={(e) => setDatos({ ...datos, publicada: e.target.checked })} />
          Mostrarla en la tienda
        </label>

        <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
          {resena ? (
            <BotonBorrar
              texto="Borrar"
              titulo="Borrar la reseña"
              confirmar="Sí, borrar"
              alBorrar={() => acciones.borrar.mutateAsync(resena.id)}
              alTerminar={alCerrar}
            >
              Se borra la reseña de {resena.autor} del sistema y de la tienda. En Google sigue estando.
            </BotonBorrar>
          ) : (
            <span />
          )}
          <div className="flex gap-3">
            <button type="button" onClick={alCerrar} className="px-4 py-2 text-sm text-suave hover:text-principal">
              Cancelar
            </button>
            <button type="submit" disabled={ocupado} className="boton-oro rounded-full px-5 py-2.5 font-semibold hover:brightness-110 disabled:opacity-50">
              {ocupado ? "Guardando…" : "Guardar"}
            </button>
          </div>
        </div>
      </form>
    </Dialogo>
  );
}
