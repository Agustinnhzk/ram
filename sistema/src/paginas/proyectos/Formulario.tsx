import { useState, type FormEvent } from "react";
import { Link, useNavigate, useParams } from "react-router";
import {
  NOMBRE_DEL_TIPO_DE_PROYECTO,
  useBorrarProyecto,
  useCrearProyecto,
  useEditarProyecto,
  useProyecto,
  type DatosDeProyecto,
  type Proyecto,
  type TipoDeProyecto,
} from "../../api/proyectos";
import { useSesion } from "../../api/sesion";
import { BotonBorrar } from "../../componentes/BotonBorrar";
import { Campo, ESTILO_DE_CAMPO } from "../../componentes/Campo";
import { useAvisar } from "../../componentes/contextoDeAvisos";
import { URL_TIENDA } from "../../utilidades/reparaciones";
import { FotosDelProyecto } from "./FotosDelProyecto";

const TIPOS = Object.keys(NOMBRE_DEL_TIPO_DE_PROYECTO) as TipoDeProyecto[];

/** Las tecnologías que más se usan, para sumarlas con un toque. */
const SUGERIDAS = ["Next.js", "React", "TypeScript", "Java", "Spring Boot", "Python", "FastAPI", "PostgreSQL", "Docker", "Android", "Tailwind CSS"];

function hoy(): string {
  const ahora = new Date();
  return new Date(ahora.getTime() - ahora.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);
}

function vacio(): DatosDeProyecto {
  return {
    tipo: "SITIO_WEB",
    titulo: "",
    cliente: null,
    resumen: "",
    desafio: "",
    solucion: "",
    resultado: null,
    tecnologias: [],
    enlace: null,
    video: null,
    fecha: hoy(),
    consentimiento: false,
    publicado: false,
  };
}

/** /proyectos/nuevo y /proyectos/:id — el proyecto; al editar, además, las capturas. */
export function Formulario() {
  const { id } = useParams();
  const { data: proyecto, isPending, isError, error } = useProyecto(id);

  if (id && isPending) return <div aria-hidden className="h-96 animate-pulse rounded-xl bg-superficie" />;
  if (id && isError) {
    return (
      <p role="alert" className="rounded-xl border border-peligro/60 bg-peligro/10 p-4">
        No se pudo cargar el proyecto: {error.message}
      </p>
    );
  }
  return <Contenido key={proyecto?.id ?? "nuevo"} proyecto={proyecto ?? null} />;
}

function Contenido({ proyecto }: { proyecto: Proyecto | null }) {
  const { data: sesion } = useSesion();
  const esDueno = sesion?.rol === "DUENO";
  const borrar = useBorrarProyecto(proyecto?.id ?? "");
  const navegar = useNavigate();

  return (
    <>
      <Link to="/proyectos" className="text-sm text-suave hover:text-oro-claro">
        ← Proyectos de software
      </Link>
      <div className="mt-2 flex flex-wrap items-end justify-between gap-3">
        <h1 className="texto-metalico text-4xl sm:text-5xl">{proyecto ? proyecto.titulo : "Nuevo proyecto"}</h1>
        {proyecto?.publicado && (
          <a
            href={`${URL_TIENDA}/desarrollo-de-software/${proyecto.slug}`}
            target="_blank"
            rel="noreferrer"
            className="text-sm text-oro underline underline-offset-4"
          >
            Ver en la tienda ↗
          </a>
        )}
      </div>
      {!esDueno && <p className="mt-2 text-suave">Solo el dueño puede cargar y publicar proyectos: acá podés verlos.</p>}

      <div className="mt-8 grid items-start gap-6 lg:grid-cols-[1fr_22rem]">
        <DatosDelProyecto proyecto={proyecto} soloLectura={!esDueno} />
        <div className="space-y-6">
          <Consejos />
          {proyecto && <FotosDelProyecto proyecto={proyecto} soloLectura={!esDueno} />}
          {proyecto && esDueno && (
            <BotonBorrar
              texto="Borrar proyecto"
              titulo="¿Borrar este proyecto?"
              confirmar="Sí, borrar el proyecto y sus fotos"
              alBorrar={() => borrar.mutateAsync()}
              alTerminar={() => navegar("/proyectos", { replace: true })}
            >
              Se borra «{proyecto.titulo}» con todas sus fotos, y deja de verse en la tienda. Si solo querés sacarlo de la tienda,
              desmarcá «Publicado».
            </BotonBorrar>
          )}
        </div>
      </div>
    </>
  );
}

function Consejos() {
  return (
    <section className="rounded-xl border border-oro/50 bg-oro/5 p-5 text-sm">
      <h2 className="text-xl">Para que luzca (y posicione)</h2>
      <ul className="mt-2 list-disc space-y-1.5 pl-5 text-suave">
        <li>Un título que diga qué es y para quién: «Sistema de turnos para un consultorio».</li>
        <li>Contá el problema con palabras del cliente, no técnicas. Las tecnologías van aparte.</li>
        <li>Si hubo un resultado concreto (más consultas, menos tiempo en caja), ponelo.</li>
        <li>Capturas en compu y en celular. Tapá datos reales de clientes, precios internos o contraseñas.</li>
        <li>Pedile permiso al cliente antes de publicar, y preguntale si quiere que se vea su nombre o solo el rubro.</li>
      </ul>
    </section>
  );
}

function DatosDelProyecto({ proyecto, soloLectura }: { proyecto: Proyecto | null; soloLectura: boolean }) {
  const crear = useCrearProyecto();
  const editar = useEditarProyecto(proyecto?.id ?? "");
  const avisar = useAvisar();
  const navegar = useNavigate();
  const [datos, setDatos] = useState<DatosDeProyecto>(proyecto ?? vacio());
  const [tecnologia, setTecnologia] = useState("");
  const enviando = crear.isPending || editar.isPending;

  const cambiar = <K extends keyof DatosDeProyecto>(campo: K, valor: DatosDeProyecto[K]) => setDatos((d) => ({ ...d, [campo]: valor }));

  function sumarTecnologia(nombre: string) {
    const limpia = nombre.replace(/,/g, " ").trim();
    if (!limpia) return;
    setDatos((d) =>
      d.tecnologias.some((t) => t.toLowerCase() === limpia.toLowerCase()) ? d : { ...d, tecnologias: [...d.tecnologias, limpia].slice(0, 12) },
    );
    setTecnologia("");
  }

  function guardar(evento: FormEvent) {
    evento.preventDefault();
    const opcional = (texto: string | null) => (texto?.trim() ? texto.trim() : null);
    const limpio: DatosDeProyecto = {
      ...datos,
      cliente: opcional(datos.cliente),
      resultado: opcional(datos.resultado),
      enlace: opcional(datos.enlace),
      video: opcional(datos.video),
    };
    if (proyecto) {
      editar.mutate(limpio, { onSuccess: () => avisar("Proyecto guardado"), onError: (e) => avisar(e.message, "error") });
      return;
    }
    crear.mutate(limpio, {
      onSuccess: ({ id }) => {
        avisar("Proyecto creado. Ahora podés agregarle capturas.");
        navegar(`/proyectos/${id}`, { replace: true });
      },
      onError: (e) => avisar(e.message, "error"),
    });
  }

  return (
    <form onSubmit={guardar} className="rounded-xl border border-borde bg-superficie p-5 sm:p-6">
      <fieldset disabled={soloLectura} className="space-y-4">
        <div className="grid gap-4 sm:grid-cols-2">
          <Campo id="tipo" etiqueta="Tipo de proyecto">
            <select id="tipo" value={datos.tipo} onChange={(e) => cambiar("tipo", e.target.value as TipoDeProyecto)} className={ESTILO_DE_CAMPO}>
              {TIPOS.map((t) => (
                <option key={t} value={t}>
                  {NOMBRE_DEL_TIPO_DE_PROYECTO[t]}
                </option>
              ))}
            </select>
          </Campo>
          <Campo id="fecha" etiqueta="Fecha de entrega">
            <input id="fecha" type="date" required max={hoy()} value={datos.fecha} onChange={(e) => cambiar("fecha", e.target.value)} className={ESTILO_DE_CAMPO} />
          </Campo>
        </div>

        <Campo id="titulo" etiqueta="Título" ayuda="Qué es y para quién. Es el título de la página en Google.">
          <input
            id="titulo"
            required
            minLength={5}
            maxLength={120}
            value={datos.titulo}
            onChange={(e) => cambiar("titulo", e.target.value)}
            placeholder="Sistema de turnos para un consultorio odontológico"
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <Campo id="cliente" etiqueta="Cliente o rubro" opcional ayuda="Como el cliente quiera que aparezca: su nombre, o solo el rubro.">
          <input
            id="cliente"
            maxLength={80}
            value={datos.cliente ?? ""}
            onChange={(e) => cambiar("cliente", e.target.value)}
            placeholder="Consultorio odontológico en Funes"
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <Campo id="resumen" etiqueta="Resumen" ayuda={`Una o dos oraciones (${datos.resumen.trim().length}/220). Va en la tarjeta y en la descripción de Google.`}>
          <textarea
            id="resumen"
            rows={2}
            required
            minLength={20}
            maxLength={220}
            value={datos.resumen}
            onChange={(e) => cambiar("resumen", e.target.value)}
            placeholder="Una agenda online donde los pacientes reservan solos y reciben un recordatorio el día anterior."
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <Texto id="desafio" etiqueta="Lo que necesitaba" requerido valor={datos.desafio} alCambiar={(v) => cambiar("desafio", v)}
          ejemplo="Daban los turnos por teléfono y WhatsApp, se superponían y muchos pacientes se olvidaban de venir." />
        <Texto id="solucion" etiqueta="Qué hicimos" requerido valor={datos.solucion} alCambiar={(v) => cambiar("solucion", v)}
          ejemplo="Desarrollamos una agenda web con reserva online, panel para la secretaria y recordatorios automáticos." />
        <Texto id="resultado" etiqueta="El resultado" opcional valor={datos.resultado ?? ""} alCambiar={(v) => cambiar("resultado", v)}
          ejemplo="Bajaron los turnos perdidos y la secretaria dejó de pasar la mañana en el teléfono." />

        <Campo id="tecnologia" etiqueta="Tecnologías" opcional ayuda="Escribí una y tocá Enter, o elegí de las sugeridas. Hasta 12.">
          <div className="flex gap-2">
            <input
              id="tecnologia"
              maxLength={30}
              value={tecnologia}
              onChange={(e) => setTecnologia(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter" || e.key === ",") {
                  e.preventDefault();
                  sumarTecnologia(tecnologia);
                }
              }}
              placeholder="Spring Boot"
              className={ESTILO_DE_CAMPO}
            />
            <button type="button" onClick={() => sumarTecnologia(tecnologia)} className="shrink-0 rounded-full border border-borde px-4 text-sm hover:border-oro">
              Sumar
            </button>
          </div>
        </Campo>
        {datos.tecnologias.length > 0 && (
          <ul className="-mt-2 flex flex-wrap gap-2" aria-label="Tecnologías elegidas">
            {datos.tecnologias.map((t) => (
              <li key={t} className="inline-flex items-center gap-1 rounded-full border border-oro/60 bg-oro/10 py-0.5 pr-1 pl-3 text-sm">
                {t}
                <button
                  type="button"
                  onClick={() => cambiar("tecnologias", datos.tecnologias.filter((x) => x !== t))}
                  aria-label={`Sacar ${t}`}
                  className="rounded-full px-1.5 text-suave hover:text-peligro"
                >
                  ×
                </button>
              </li>
            ))}
          </ul>
        )}
        <div className="flex flex-wrap gap-1.5">
          {SUGERIDAS.filter((s) => !datos.tecnologias.some((t) => t.toLowerCase() === s.toLowerCase())).map((s) => (
            <button key={s} type="button" onClick={() => sumarTecnologia(s)} className="rounded-full border border-borde px-2.5 py-0.5 text-xs text-suave hover:border-oro hover:text-principal">
              + {s}
            </button>
          ))}
        </div>

        <Campo id="enlace" etiqueta="Link del sitio" opcional ayuda="Si es una web y el cliente quiere que se vea. Aparece como «Ver el sitio».">
          <input
            id="enlace"
            type="text"
            inputMode="url"
            autoComplete="off"
            maxLength={300}
            value={datos.enlace ?? ""}
            onChange={(e) => cambiar("enlace", e.target.value)}
            placeholder="https://www.ejemplo.com.ar"
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <Campo
          id="video"
          etiqueta="Link del video"
          opcional
          ayuda="Un reel de Instagram o un video de YouTube mostrando el sistema en uso («Compartir» → «Copiar enlace»)."
        >
          <input
            id="video"
            type="text"
            inputMode="url"
            autoComplete="off"
            maxLength={300}
            value={datos.video ?? ""}
            onChange={(e) => cambiar("video", e.target.value)}
            placeholder="https://www.youtube.com/watch?v=…"
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <div className="space-y-2 rounded-lg border border-borde p-4">
          <label className="flex items-start gap-2">
            <input
              type="checkbox"
              className="mt-1"
              checked={datos.consentimiento}
              onChange={(e) => setDatos((d) => ({ ...d, consentimiento: e.target.checked, publicado: e.target.checked && d.publicado }))}
            />
            <span>
              El cliente dio permiso para publicarlo
              <span className="block text-xs text-suave">Sin esto no se puede publicar.</span>
            </span>
          </label>
          <label className={`flex items-start gap-2 ${datos.consentimiento ? "" : "opacity-50"}`}>
            <input
              type="checkbox"
              className="mt-1"
              disabled={!datos.consentimiento}
              checked={datos.publicado}
              onChange={(e) => cambiar("publicado", e.target.checked)}
            />
            <span>
              Publicado
              <span className="block text-xs text-suave">Se ve en la tienda, en Desarrollo de software.</span>
            </span>
          </label>
        </div>
      </fieldset>

      {!soloLectura && (
        <div className="mt-6 flex justify-end">
          <button type="submit" disabled={enviando} className="boton-oro rounded-full px-6 py-2.5 font-semibold hover:brightness-110 disabled:opacity-50">
            {enviando ? "Guardando…" : proyecto ? "Guardar cambios" : "Crear proyecto"}
          </button>
        </div>
      )}
    </form>
  );
}

function Texto(props: { id: string; etiqueta: string; valor: string; alCambiar: (valor: string) => void; ejemplo: string; requerido?: boolean; opcional?: boolean }) {
  return (
    <Campo id={props.id} etiqueta={props.etiqueta} opcional={props.opcional}>
      <textarea
        id={props.id}
        rows={3}
        required={props.requerido}
        minLength={props.requerido ? 3 : undefined}
        maxLength={1500}
        value={props.valor}
        onChange={(e) => props.alCambiar(e.target.value)}
        placeholder={props.ejemplo}
        className={ESTILO_DE_CAMPO}
      />
    </Campo>
  );
}
