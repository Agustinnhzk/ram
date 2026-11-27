import { useState, type FormEvent } from "react";
import { Link } from "react-router";
import { NOMBRE_DE_PIEZA, PIEZAS, useEditarModeloDePc, useModelosDePc, type ModeloDePc, type Pieza } from "../api/armaTuPc";
import { useProductos, type ResumenDeProducto, type TipoComponente } from "../api/productos";
import { useSesion } from "../api/sesion";
import { Campo, ESTILO_DE_CAMPO } from "../componentes/Campo";
import { useAvisar } from "../componentes/contextoDeAvisos";
import { formatearPrecio } from "../utilidades/formato";
import { urlDeImagen } from "../utilidades/imagenes";
import { URL_TIENDA } from "../utilidades/reparaciones";

/**
 * /arma-tu-pc — las PC prearmadas de Armá tu PC (ADR-019): "Oficina y estudio", "Gamer inicial" y "Gamer avanzada".
 * Se elige cada pieza entre los componentes cargados en Productos. Un modelo sin piezas no se ve en la tienda.
 * La compatibilidad (socket, memoria, formato, potencia) la revisa la tienda en el resumen: conviene abrir el
 * modelo ahí después de guardarlo.
 */
export function ArmaTuPc() {
  const { data: sesion } = useSesion();
  const esDueno = sesion?.rol === "DUENO";
  const { data: modelos, isPending } = useModelosDePc();
  const { data: productos } = useProductos();

  return (
    <>
      <h1 className="texto-metalico text-4xl sm:text-5xl">Armá tu PC</h1>
      <p className="mt-2 max-w-prose text-suave">
        Las PC prearmadas que aparecen al entrar a Armá tu PC en la tienda. El cliente parte de una y le cambia lo que quiera.
        Las piezas salen de los componentes cargados en{" "}
        <Link to="/productos" className="text-oro underline underline-offset-4">
          Productos
        </Link>
        . Un modelo sin piezas no se muestra en la tienda.
      </p>

      {isPending && <div aria-hidden className="mt-6 h-96 animate-pulse rounded-xl bg-superficie" />}
      {modelos && (
        <div className="mt-6 grid gap-6 xl:grid-cols-3">
          {modelos.map((m) => (
            <FormularioDeModelo key={m.slug} modelo={m} productos={productos ?? []} editable={esDueno} />
          ))}
        </div>
      )}
    </>
  );
}

function FormularioDeModelo({ modelo, productos, editable }: { modelo: ModeloDePc; productos: ResumenDeProducto[]; editable: boolean }) {
  const editar = useEditarModeloDePc(modelo.slug);
  const avisar = useAvisar();
  const [nombre, setNombre] = useState(modelo.nombre);
  const [descripcion, setDescripcion] = useState(modelo.descripcion);
  const [piezas, setPiezas] = useState<Record<Pieza, string | null>>(
    () => Object.fromEntries(PIEZAS.map((p) => [p, modelo.componentes[p] ?? null])) as Record<Pieza, string | null>,
  );

  const elegidos = PIEZAS.map((p) => productos.find((x) => x.id === piezas[p])).filter((x) => x !== undefined);
  const sinPrecio = elegidos.some((p) => p.precioVigente === null);
  const total = elegidos.reduce((suma, p) => suma + (p.precioVigente ?? 0), 0);
  const vacias = PIEZAS.filter((p) => p !== "gpu" && !piezas[p]);

  async function guardar(evento: FormEvent) {
    evento.preventDefault();
    try {
      await editar.mutateAsync({ nombre, descripcion, piezas });
      avisar(`Guardado: ${nombre}`);
    } catch (e) {
      avisar(e instanceof Error ? e.message : "No se pudo guardar", "error");
    }
  }

  const prefijo = `modelo-${modelo.slug}`;
  return (
    <form onSubmit={guardar} className="flex flex-col gap-4 rounded-xl border border-borde bg-superficie p-5">
      <fieldset disabled={!editable || editar.isPending} className="space-y-4">
        <Campo id={`${prefijo}-nombre`} etiqueta="Nombre">
          <input id={`${prefijo}-nombre`} value={nombre} maxLength={60} onChange={(e) => setNombre(e.target.value)} className={ESTILO_DE_CAMPO} />
        </Campo>
        <Campo id={`${prefijo}-descripcion`} etiqueta="Para qué sirve" opcional>
          <textarea
            id={`${prefijo}-descripcion`}
            value={descripcion}
            maxLength={300}
            rows={2}
            onChange={(e) => setDescripcion(e.target.value)}
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        {PIEZAS.map((pieza) => {
          const opciones = productos.filter((p) => p.tipoComponente === (pieza.toUpperCase() as TipoComponente));
          const elegido = productos.find((p) => p.id === piezas[pieza]);
          const id = `${prefijo}-${pieza}`;
          return (
            <Campo key={pieza} id={id} etiqueta={NOMBRE_DE_PIEZA[pieza]}>
              <div className="flex items-center gap-3">
                {elegido?.miniatura ? (
                  <img src={urlDeImagen(elegido.miniatura)} alt="" className="size-11 shrink-0 rounded-md bg-white object-contain p-0.5" />
                ) : (
                  <span aria-hidden className="size-11 shrink-0 rounded-md border border-dashed border-borde" />
                )}
                <select
                  id={id}
                  value={piezas[pieza] ?? ""}
                  onChange={(e) => setPiezas({ ...piezas, [pieza]: e.target.value || null })}
                  className={ESTILO_DE_CAMPO}
                >
                  <option value="">{pieza === "gpu" ? "Sin placa de video (gráficos del procesador)" : "— Sin elegir —"}</option>
                  {opciones.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.nombre} · {formatearPrecio(p.precioVigente)}
                    </option>
                  ))}
                </select>
              </div>
              {opciones.length === 0 && (
                <p className="mt-1 text-xs text-aviso">No hay componentes de este tipo cargados en Productos.</p>
              )}
            </Campo>
          );
        })}
      </fieldset>

      <div className="mt-auto border-t border-borde pt-4">
        <p className="text-sm text-suave">Total de las piezas (sin el armado)</p>
        <p className="numeros font-display text-3xl font-bold">{sinPrecio ? "A consultar" : formatearPrecio(total)}</p>
        {vacias.length > 0 && (
          <p className="mt-1 text-xs text-suave">
            Sin elegir: {vacias.map((p) => NOMBRE_DE_PIEZA[p].toLowerCase()).join(", ")}.
          </p>
        )}
        <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
          <a
            href={`${URL_TIENDA}/arma-tu-pc`}
            target="_blank"
            rel="noreferrer"
            className="text-sm text-oro underline underline-offset-4"
          >
            Ver en la tienda
          </a>
          {editable && (
            <button type="submit" disabled={editar.isPending} className="boton-oro rounded-full px-5 py-2.5 font-semibold hover:brightness-110 disabled:opacity-50">
              {editar.isPending ? "Guardando…" : "Guardar"}
            </button>
          )}
        </div>
      </div>
    </form>
  );
}
