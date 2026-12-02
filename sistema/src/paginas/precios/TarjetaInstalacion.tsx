import { useState, type FormEvent } from "react";
import {
  NOMBRE_DE_CUESTIONARIO,
  useConfigurarInstalacion,
  useInstalaciones,
  type Cuestionario,
  type InstalacionDeCategoria,
} from "../../api/instalacion";
import { ESTILO_DE_CAMPO } from "../../componentes/Campo";
import { useAvisar } from "../../componentes/contextoDeAvisos";
import { leerPrecio } from "../../utilidades/formato";

/**
 * "Quiero la instalación" (ADR-020): por cada categoría que se instala a domicilio, qué preguntas se le hacen al
 * cliente antes de mandarte el WhatsApp, y si se muestra un precio de referencia ("Instalación desde $ X").
 */
export function TarjetaInstalacion({ esDueno }: { esDueno: boolean }) {
  const { data: instalaciones } = useInstalaciones();
  if (!instalaciones?.length) return null;

  return (
    <section aria-labelledby="titulo-instalacion" className="mt-4 rounded-xl border border-borde bg-superficie p-4">
      <h2 id="titulo-instalacion" className="font-semibold">
        Instalación a domicilio (botón "Quiero la instalación")
      </h2>
      <p className="text-sm text-suave">
        El cliente contesta unas preguntas y te llega un WhatsApp con todo. El precio "desde" es opcional: vacío = no se muestra.
      </p>
      <ul className="mt-3 divide-y divide-borde">
        {instalaciones.map((i) => (
          <FilaDeInstalacion key={i.categoria} instalacion={i} esDueno={esDueno} />
        ))}
      </ul>
    </section>
  );
}

function FilaDeInstalacion({ instalacion: i, esDueno }: { instalacion: InstalacionDeCategoria; esDueno: boolean }) {
  const configurar = useConfigurarInstalacion();
  const avisar = useAvisar();
  const [cuestionario, setCuestionario] = useState<Cuestionario>(i.cuestionario);
  const [desde, setDesde] = useState(i.desde == null ? "" : String(i.desde));

  function guardar(evento: FormEvent) {
    evento.preventDefault();
    const precio = desde.trim() ? leerPrecio(desde) : null;
    if (desde.trim() && precio === null) return avisar("El precio tiene que ser un número de pesos, sin centavos", "error");
    configurar.mutate(
      { categoria: i.categoria, cuestionario, desde: precio },
      { onSuccess: () => avisar(`Instalación de ${i.nombreCategoria} actualizada`), onError: (e) => avisar(e.message, "error") },
    );
  }

  const id = `instalacion-${i.categoria}`;
  return (
    <li>
      <form onSubmit={guardar} className="flex flex-wrap items-end gap-3 py-3">
        <p className="min-w-32 flex-1 font-semibold">{i.nombreCategoria}</p>
        <fieldset disabled={!esDueno} className="flex flex-wrap items-end gap-2">
          <div>
            <label htmlFor={`${id}-preguntas`} className="block text-xs text-suave">
              Preguntas
            </label>
            <select
              id={`${id}-preguntas`}
              value={cuestionario}
              onChange={(e) => setCuestionario(e.target.value as Cuestionario)}
              className={ESTILO_DE_CAMPO}
            >
              {(Object.keys(NOMBRE_DE_CUESTIONARIO) as Cuestionario[]).map((c) => (
                <option key={c} value={c}>
                  {NOMBRE_DE_CUESTIONARIO[c]}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor={`${id}-desde`} className="block text-xs text-suave">
              Desde $
            </label>
            <input
              id={`${id}-desde`}
              inputMode="numeric"
              value={desde}
              onChange={(e) => setDesde(e.target.value)}
              placeholder="Sin precio"
              className={`numeros w-36 ${ESTILO_DE_CAMPO}`}
            />
          </div>
          <button type="submit" disabled={configurar.isPending} className="h-10 rounded-full border border-borde px-4 text-sm font-semibold hover:border-oro">
            Guardar
          </button>
        </fieldset>
      </form>
    </li>
  );
}
