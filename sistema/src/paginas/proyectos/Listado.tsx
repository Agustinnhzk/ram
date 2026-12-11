import { useMemo, useState } from "react";
import { Link, useNavigate } from "react-router";
import { useSesion } from "../../api/sesion";
import { NOMBRE_DEL_TIPO_DE_PROYECTO, useProyectos } from "../../api/proyectos";
import { IconoCodigo, IconoLupa } from "../../componentes/Iconos";
import { urlDeImagen } from "../../utilidades/imagenes";
import { normalizar } from "../../utilidades/texto";

type Vista = "todos" | "publicados" | "borradores";

const VISTAS: { valor: Vista; texto: string }[] = [
  { valor: "todos", texto: "Todos" },
  { valor: "publicados", texto: "Publicados" },
  { valor: "borradores", texto: "Sin publicar" },
];

const fecha = new Intl.DateTimeFormat("es-AR", { dateStyle: "medium", timeZone: "UTC" });

/** /proyectos — el portfolio de software que se muestra en la tienda, en Desarrollo de software (ADR-022). */
export function Listado() {
  const { data: sesion } = useSesion();
  const { data: proyectos, isPending, isError, error } = useProyectos();
  const [busqueda, setBusqueda] = useState("");
  const [vista, setVista] = useState<Vista>("todos");
  const navegar = useNavigate();
  const esDueno = sesion?.rol === "DUENO";

  const visibles = useMemo(() => {
    const palabras = normalizar(busqueda).split(/\s+/).filter(Boolean);
    return (proyectos ?? []).filter((t) => {
      if (vista === "publicados" && !t.publicado) return false;
      if (vista === "borradores" && t.publicado) return false;
      const texto = normalizar(`${t.titulo} ${t.cliente ?? ""} ${t.tecnologias.join(" ")} ${NOMBRE_DEL_TIPO_DE_PROYECTO[t.tipo]}`);
      return palabras.every((palabra) => texto.includes(palabra));
    });
  }, [proyectos, busqueda, vista]);

  return (
    <>
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="texto-metalico text-4xl sm:text-5xl">Proyectos de software</h1>
          <p className="mt-2 max-w-prose text-suave">
            Los sitios, sistemas y apps que desarrollaste. Se muestran en la tienda, en Desarrollo de software: son la mejor
            prueba de lo que sabés hacer.
          </p>
        </div>
        {esDueno && (
          <Link to="/proyectos/nuevo" className="boton-oro rounded-full px-5 py-2.5 font-semibold hover:brightness-110">
            + Nuevo proyecto
          </Link>
        )}
      </div>

      <div className="mt-6 flex min-w-60 items-center rounded-full border border-borde bg-superficie pl-4 focus-within:border-oro">
        <IconoLupa className="size-5 text-suave" />
        <label htmlFor="buscar-proyecto" className="sr-only">
          Buscar proyecto
        </label>
        <input
          id="buscar-proyecto"
          type="search"
          value={busqueda}
          onChange={(e) => setBusqueda(e.target.value)}
          placeholder="Buscar por título, cliente o tecnología…"
          className="w-full bg-transparent px-3 py-2 text-principal placeholder:text-suave/70 focus:outline-none"
        />
      </div>
      <div className="mt-3 flex flex-wrap gap-2" role="group" aria-label="Qué proyectos ver">
        {VISTAS.map((v) => (
          <button
            key={v.valor}
            type="button"
            aria-pressed={vista === v.valor}
            onClick={() => setVista(v.valor)}
            className={`rounded-full border px-3 py-1 text-xs ${vista === v.valor ? "border-oro bg-oro/15 text-oro-claro" : "border-borde text-suave hover:border-oro"}`}
          >
            {v.texto}
          </button>
        ))}
      </div>

      {isPending && <div aria-hidden className="mt-6 h-80 animate-pulse rounded-xl bg-superficie" />}
      {isError && (
        <p role="alert" className="mt-6 rounded-xl border border-peligro/60 bg-peligro/10 p-4">
          No se pudieron cargar los proyectos: {error.message}
        </p>
      )}
      {proyectos && proyectos.length === 0 && (
        <div className="mt-6 rounded-xl border border-dashed border-borde px-6 py-12 text-center">
          <p className="font-semibold text-principal">Todavía no cargaste ningún proyecto</p>
          <p className="mx-auto mt-2 max-w-md text-sm text-suave">
            Cargá uno por cada sitio, sistema o app que quieras mostrar: qué necesitaba el cliente, qué hiciste, con qué
            tecnologías y un par de capturas. Esta misma web y el sistema de RAM pueden ser el primero.
          </p>
        </div>
      )}
      {proyectos && proyectos.length > 0 && visibles.length === 0 && (
        <p className="mt-6 rounded-xl border border-dashed border-borde px-6 py-12 text-center">No hay proyectos que coincidan.</p>
      )}

      {visibles.length > 0 && (
        <ul className="mt-6 divide-y divide-borde rounded-xl border border-borde">
          {visibles.map((t) => (
            <li key={t.id}>
              <button
                type="button"
                onClick={() => navegar(`/proyectos/${t.id}`)}
                className="flex w-full items-center gap-4 px-4 py-3 text-left hover:bg-superficie"
              >
                <span className="grid size-14 shrink-0 place-items-center overflow-hidden rounded-lg border border-borde bg-fondo">
                  {t.miniatura ? (
                    <img src={urlDeImagen(t.miniatura)} alt="" loading="lazy" className="size-full object-cover" />
                  ) : (
                    <IconoCodigo className="size-7 text-suave" />
                  )}
                </span>
                <span className="min-w-0 flex-1">
                  <span className="block truncate font-semibold text-principal">{t.titulo}</span>
                  <span className="flex flex-wrap gap-x-3 text-xs text-suave">
                    <span>{NOMBRE_DEL_TIPO_DE_PROYECTO[t.tipo]}</span>
                    {t.cliente && <span>· {t.cliente}</span>}
                    <span>· {fecha.format(new Date(t.fecha))}</span>
                  </span>
                </span>
                <span className={`shrink-0 text-xs font-semibold ${t.publicado ? "text-exito" : "text-aviso"}`}>
                  {t.publicado ? "Publicado" : "Sin publicar"}
                </span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
