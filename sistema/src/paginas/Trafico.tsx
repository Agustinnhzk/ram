import { useState } from "react";
import { Link } from "react-router";
import { useSesion } from "../api/sesion";
import { useCodigosQr, useResumenDeTrafico, type FilaDeTrafico } from "../api/trafico";
import { ESTILO_DE_CAMPO } from "../componentes/Campo";
import { hoyEnArgentina, nombreDeFuente, POCOS_DATOS, primeroDelMes, restarDias } from "../utilidades/trafico";

type Rango = { desde: string; hasta: string };

const RAPIDOS: { texto: string; rango: (hoy: string) => Rango }[] = [
  { texto: "Hoy", rango: (hoy) => ({ desde: hoy, hasta: hoy }) },
  { texto: "Últimos 7 días", rango: (hoy) => ({ desde: restarDias(hoy, 6), hasta: hoy }) },
  { texto: "Últimos 30 días", rango: (hoy) => ({ desde: restarDias(hoy, 29), hasta: hoy }) },
  { texto: "Este mes", rango: (hoy) => ({ desde: primeroDelMes(hoy), hasta: hoy }) },
];

/** Cómo le fue a una fuente, comparada con el promedio. */
type Nivel = "mejor" | "bien" | "normal" | "pocos";

function nivelDe(fila: FilaDeTrafico, total: FilaDeTrafico, mejor: string | null): Nivel {
  if (fila.llegadas < POCOS_DATOS) return "pocos";
  if (fila.fuente === mejor) return "mejor";
  return fila.conversion >= total.conversion ? "bien" : "normal";
}

const ESTILO_DE_NIVEL: Record<Nivel, { barra: string; texto: string; etiqueta?: string }> = {
  mejor: { barra: "bg-exito", texto: "text-exito font-semibold", etiqueta: "La que más convierte" },
  bien: { barra: "bg-exito/70", texto: "text-exito" },
  normal: { barra: "bg-oro", texto: "text-oro-claro" },
  pocos: { barra: "bg-suave/40", texto: "text-suave", etiqueta: "Pocos datos" },
};

/**
 * /trafico — de dónde llega la gente a la tienda y cuántos terminan escribiendo por WhatsApp (ADR-021).
 * Sin Google Analytics ni cookies: lo mide la propia tienda.
 */
export function Trafico() {
  const { data: sesion } = useSesion();
  const hoy = hoyEnArgentina();
  const [rango, setRango] = useState<Rango>(() => RAPIDOS[2].rango(hoy));
  const rangoValido = rango.desde <= rango.hasta;
  const { data: resumen, isPending, error } = useResumenDeTrafico(rango.desde, rango.hasta);
  const { data: codigos } = useCodigosQr();
  // Los códigos QR se muestran con su descripción ("Sticker de alarmas") en vez de "st-alarma".
  const descripciones = new Map(codigos?.map((c) => [c.codigo, c.descripcion]) ?? []);
  const nombre = (fuente: string) => descripciones.get(fuente) || nombreDeFuente(fuente);

  if (sesion && sesion.rol !== "DUENO") {
    return <p className="rounded-xl border border-borde bg-superficie p-6">El tráfico de la tienda lo ve solo el dueño.</p>;
  }

  // La mejor: la de mayor conversión entre las que tienen datos suficientes.
  const conDatos = resumen?.fuentes.filter((f) => f.llegadas >= POCOS_DATOS && f.clicsWhatsapp > 0) ?? [];
  const mejor = conDatos.length > 1 ? conDatos.reduce((a, b) => (b.conversion > a.conversion ? b : a)).fuente : null;
  // La barra más larga es la mejor con datos suficientes: un 100 % de 1 visita no achica a las demás.
  const maxConversion = Math.max(1, ...(resumen?.fuentes.filter((f) => f.llegadas >= POCOS_DATOS).map((f) => f.conversion) ?? []));

  return (
    <>
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="texto-metalico text-4xl sm:text-5xl">Tráfico</h1>
          <p className="mt-2 max-w-prose text-suave">
            De dónde llega la gente a la tienda y cuántos terminan escribiendo por WhatsApp. Lo mide la propia tienda: sin cookies ni datos
            personales.
          </p>
        </div>
        <Link to="/codigos-qr" className="rounded-full border border-borde px-4 py-2 text-sm hover:border-oro hover:text-oro-claro">
          Códigos QR y links →
        </Link>
      </div>

      <div className="mt-6 flex flex-wrap items-end gap-3">
        <div className="flex flex-wrap gap-2" role="group" aria-label="Rangos rápidos">
          {RAPIDOS.map(({ texto, rango: calcular }) => {
            const r = calcular(hoy);
            const elegido = r.desde === rango.desde && r.hasta === rango.hasta;
            return (
              <button
                key={texto}
                type="button"
                aria-pressed={elegido}
                onClick={() => setRango(r)}
                className={`rounded-full border px-4 py-2 text-sm ${elegido ? "border-oro bg-oro font-semibold text-negro" : "border-borde hover:border-oro"}`}
              >
                {texto}
              </button>
            );
          })}
        </div>
        <div className="flex items-end gap-2">
          <label className="text-sm text-suave">
            Desde
            <input
              type="date"
              value={rango.desde}
              max={hoy}
              onChange={(e) => setRango({ ...rango, desde: e.target.value })}
              className={`${ESTILO_DE_CAMPO} mt-1 block py-2`}
            />
          </label>
          <label className="text-sm text-suave">
            Hasta
            <input
              type="date"
              value={rango.hasta}
              max={hoy}
              onChange={(e) => setRango({ ...rango, hasta: e.target.value })}
              className={`${ESTILO_DE_CAMPO} mt-1 block py-2`}
            />
          </label>
        </div>
      </div>
      {!rangoValido && <p className="mt-3 text-sm text-peligro">La fecha "desde" tiene que ser anterior a "hasta".</p>}
      {error && <p className="mt-3 text-sm text-peligro">{error.message}</p>}

      {rangoValido && isPending && <div aria-hidden className="mt-6 h-64 animate-pulse rounded-xl bg-superficie" />}

      {resumen && (
        <>
          <dl className="mt-6 grid gap-4 sm:grid-cols-3">
            <Dato titulo="Llegadas" valor={resumen.total.llegadas} ayuda={`${resumen.total.visitas} visitas + ${resumen.total.escaneos} escaneos de QR`} />
            <Dato titulo="Clics a WhatsApp" valor={resumen.total.clicsWhatsapp} ayuda="Tocaron algún botón de WhatsApp" />
            <Dato titulo="Conversión" valor={`${formatearPorcentaje(resumen.total.conversion)}`} ayuda="De cada 100 que llegan, cuántos escriben" />
          </dl>

          {resumen.fuentes.length === 0 ? (
            <p className="mt-6 rounded-xl border border-dashed border-borde px-6 py-12 text-center">
              Todavía no hay visitas en estas fechas. Probá abrir la tienda con <code className="text-oro-claro">?ref=prueba</code> al final del link.
            </p>
          ) : (
            <div className="mt-6 overflow-x-auto rounded-xl border border-borde">
              <table className="w-full min-w-[40rem] text-left text-sm">
                <thead className="bg-superficie text-suave">
                  <tr>
                    <th scope="col" className="px-4 py-3 font-normal">Fuente</th>
                    <th scope="col" className="px-4 py-3 text-right font-normal">Visitas</th>
                    <th scope="col" className="px-4 py-3 text-right font-normal">Escaneos QR</th>
                    <th scope="col" className="px-4 py-3 text-right font-normal">Clics WhatsApp</th>
                    <th scope="col" className="w-64 px-4 py-3 font-normal">Conversión</th>
                  </tr>
                </thead>
                <tbody>
                  {resumen.fuentes.map((f) => {
                    const nivel = nivelDe(f, resumen.total, mejor);
                    const estilo = ESTILO_DE_NIVEL[nivel];
                    return (
                      <tr key={f.fuente} className="border-t border-borde">
                        <th scope="row" className="px-4 py-3 font-semibold">
                          {nombre(f.fuente)}
                          {descripciones.has(f.fuente) && <span className="ml-2 rounded bg-oro/15 px-1.5 py-0.5 text-xs font-normal text-oro-claro">QR</span>}
                          {nombre(f.fuente).toLowerCase() !== f.fuente && <span className="ml-2 text-xs font-normal text-suave">{f.fuente}</span>}
                        </th>
                        <td className="px-4 py-3 text-right tabular-nums">{f.visitas}</td>
                        <td className="px-4 py-3 text-right tabular-nums">{f.escaneos || "—"}</td>
                        <td className="px-4 py-3 text-right tabular-nums">{f.clicsWhatsapp}</td>
                        <td className="px-4 py-3">
                          <div className="flex items-center gap-3">
                            <div className="h-2 flex-1 overflow-hidden rounded-full bg-superficie-alta" aria-hidden>
                              <div className={`h-full rounded-full ${estilo.barra}`} style={{ width: `${Math.min(100, (f.conversion / maxConversion) * 100)}%` }} />
                            </div>
                            <span className={`w-14 text-right tabular-nums ${estilo.texto}`}>{formatearPorcentaje(f.conversion)}</span>
                          </div>
                          {estilo.etiqueta && <p className={`mt-1 text-xs ${nivel === "pocos" ? "text-suave" : "text-exito"}`}>{estilo.etiqueta}</p>}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}

          <details className="mt-6 rounded-xl border border-borde bg-superficie p-5 text-sm">
            <summary className="cursor-pointer font-semibold">¿Cómo se lee?</summary>
            <ul className="mt-3 list-disc space-y-1.5 pl-5 text-suave">
              <li>
                <strong className="text-principal">Visitas:</strong> personas que entraron a la tienda (una por vez que abren la página, no por cada
                página que miran).
              </li>
              <li>
                <strong className="text-principal">Escaneos QR:</strong> entraron por un QR o un link corto (/q/...). Se ven en la fila con el
                nombre del código.
              </li>
              <li>
                <strong className="text-principal">Conversión:</strong> de las que llegaron por esa fuente, qué porcentaje tocó WhatsApp.{" "}
                <span className="text-exito">Verde</span>: por encima del promedio. <span className="text-oro-claro">Dorado</span>: por debajo.{" "}
                Gris: menos de {POCOS_DATOS} llegadas, todavía no alcanza para sacar conclusiones.
              </li>
              <li>
                <strong className="text-principal">Directo:</strong> escribieron la dirección, usaron un favorito, o vinieron de una app que no
                avisa de dónde viene (pasa con algunos links de WhatsApp o Instagram). Por eso conviene usar los links con ?ref= o /q/.
              </li>
              <li>Los robots (Google, vistas previas de WhatsApp) no se cuentan.</li>
            </ul>
          </details>
        </>
      )}
    </>
  );
}

function Dato({ titulo, valor, ayuda }: { titulo: string; valor: number | string; ayuda: string }) {
  return (
    <div className="rounded-xl border border-borde bg-superficie p-5">
      <dt className="text-sm text-suave">{titulo}</dt>
      <dd className="mt-1 font-display text-4xl font-bold italic text-principal tabular-nums">{valor}</dd>
      <dd className="mt-1 text-xs text-suave">{ayuda}</dd>
    </div>
  );
}

function formatearPorcentaje(valor: number): string {
  return `${valor.toLocaleString("es-AR", { maximumFractionDigits: 1 })} %`;
}
