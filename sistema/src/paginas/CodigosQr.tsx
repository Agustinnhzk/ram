import { useState, type FormEvent } from "react";
import { Link } from "react-router";
import { useSesion } from "../api/sesion";
import { useAccionesDeCodigosQr, useCodigosQr, type CodigoQr } from "../api/trafico";
import { Campo, ESTILO_DE_CAMPO } from "../componentes/Campo";
import { useAvisar } from "../componentes/contextoDeAvisos";
import { Dialogo } from "../componentes/Dialogo";
import { chatDeWhatsApp, linkDeChat, numeroVisible, rutaDeDestino, urlDeCodigo, type ChatDeWhatsApp } from "../utilidades/trafico";

/**
 * /codigos-qr — los links cortos de la tienda (ADR-021): https://DOMINIO/q/{codigo} lleva a la página que diga el
 * destino (una página de la tienda o un chat de WhatsApp) y cuenta la visita con ese nombre. Sirven para los QR
 * impresos, la bio de Instagram o el estado de WhatsApp. El destino se cambia cuando quieras; el código no,
 * porque puede estar impreso.
 */
export function CodigosQr() {
  const { data: sesion } = useSesion();
  const { data: codigos, isPending } = useCodigosQr();
  const [editando, setEditando] = useState<CodigoQr | "nuevo" | null>(null);
  const avisar = useAvisar();

  if (sesion && sesion.rol !== "DUENO") {
    return <p className="rounded-xl border border-borde bg-superficie p-6">Los códigos QR los maneja solo el dueño.</p>;
  }

  async function copiar(texto: string) {
    try {
      await navigator.clipboard.writeText(texto);
      avisar("Link copiado");
    } catch {
      avisar("No se pudo copiar: seleccioná el link y copialo a mano", "error");
    }
  }

  return (
    <>
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="texto-metalico text-4xl sm:text-5xl">Códigos QR y links</h1>
          <p className="mt-2 max-w-prose text-suave">
            Cada código es un link corto que cuenta de dónde vino la gente. Usalo para un QR impreso, la bio de Instagram o el estado de WhatsApp,
            y mirá los resultados en{" "}
            <Link to="/trafico" className="text-oro underline underline-offset-4">
              Tráfico
            </Link>
            .
          </p>
        </div>
        <button type="button" onClick={() => setEditando("nuevo")} className="boton-oro rounded-full px-5 py-2.5 font-semibold hover:brightness-110">
          + Nuevo código
        </button>
      </div>

      {isPending && <div aria-hidden className="mt-6 h-64 animate-pulse rounded-xl bg-superficie" />}
      {codigos && codigos.length === 0 && (
        <p className="mt-6 rounded-xl border border-dashed border-borde px-6 py-12 text-center">Todavía no hay códigos.</p>
      )}
      {codigos && codigos.length > 0 && (
        <ul className="mt-6 space-y-3">
          {codigos.map((c) => {
            const url = urlDeCodigo(c.codigo);
            return (
              <li key={c.codigo} className="rounded-xl border border-borde bg-superficie p-5">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div className="min-w-0">
                    <p className="font-display text-xl font-bold italic">{c.codigo}</p>
                    {c.descripcion && <p className="text-sm text-suave">{c.descripcion}</p>}
                  </div>
                  <button type="button" onClick={() => setEditando(c)} className="text-sm text-oro underline underline-offset-4">
                    Editar
                  </button>
                </div>
                <div className="mt-3 flex flex-wrap items-center gap-2">
                  <code className="min-w-0 rounded-lg border border-borde bg-fondo px-3 py-2 text-sm break-all text-oro-claro select-all">{url}</code>
                  <button
                    type="button"
                    onClick={() => copiar(url)}
                    className="rounded-full border border-borde px-4 py-2 text-sm hover:border-oro hover:text-oro-claro"
                  >
                    Copiar
                  </button>
                </div>
                <Destino destino={c.destino} />
              </li>
            );
          })}
        </ul>
      )}

      {editando && (
        <DialogoCodigo
          codigo={editando === "nuevo" ? null : editando}
          // El número de otro código que ya abre WhatsApp, para no escribirlo de nuevo.
          numeroSugerido={codigos?.map((c) => chatDeWhatsApp(c.destino)?.numero).find(Boolean) ?? ""}
          alCerrar={() => setEditando(null)}
        />
      )}
    </>
  );
}

function Destino({ destino }: { destino: string }) {
  const chat = chatDeWhatsApp(destino);
  if (chat) {
    return (
      <p className="mt-2 text-sm text-suave">
        Abre <span className="font-semibold text-exito">WhatsApp</span> ({numeroVisible(chat.numero)})
        {chat.mensaje && (
          <>
            {" "}
            con el mensaje <span className="text-principal">“{chat.mensaje}”</span>
          </>
        )}
      </p>
    );
  }
  return (
    <p className="mt-2 text-sm text-suave">
      Lleva a <span className="text-principal">{destino === "/" ? "el inicio de la tienda" : destino}</span>
    </p>
  );
}

type TipoDeDestino = "pagina" | "whatsapp";

function DialogoCodigo({ codigo, numeroSugerido, alCerrar }: { codigo: CodigoQr | null; numeroSugerido: string; alCerrar: () => void }) {
  const acciones = useAccionesDeCodigosQr();
  const avisar = useAvisar();
  const chatActual = codigo ? chatDeWhatsApp(codigo.destino) : null;
  const [tipo, setTipo] = useState<TipoDeDestino>(chatActual ? "whatsapp" : "pagina");
  const [datos, setDatos] = useState<CodigoQr>({
    codigo: codigo?.codigo ?? "",
    descripcion: codigo?.descripcion ?? "",
    destino: codigo && !chatActual ? codigo.destino : "/",
  });
  const [chat, setChat] = useState<ChatDeWhatsApp>(chatActual ?? { numero: numeroSugerido, mensaje: "¡Hola! Quiero consultar por..." });
  const ocupado = acciones.crear.isPending || acciones.editar.isPending;

  async function guardar(evento: FormEvent) {
    evento.preventDefault();
    const destino = tipo === "whatsapp" ? linkDeChat(chat) : rutaDeDestino(datos.destino);
    const limpio = { ...datos, codigo: datos.codigo.trim().toLowerCase(), destino };
    try {
      if (codigo) await acciones.editar.mutateAsync(limpio);
      else await acciones.crear.mutateAsync(limpio);
      avisar(codigo ? "Código guardado" : "Código creado");
      alCerrar();
    } catch (e) {
      avisar(e instanceof Error ? e.message : "No se pudo guardar", "error");
    }
  }

  return (
    <Dialogo abierto alCerrar={alCerrar} titulo={codigo ? `Editar "${codigo.codigo}"` : "Nuevo código"} ancho="max-w-lg">
      <form onSubmit={guardar} className="space-y-4">
        {!codigo && (
          <Campo
            id="qr-codigo"
            etiqueta="Código"
            ayuda="Corto, en minúsculas, sin espacios (letras, números, - y _). No se puede cambiar después: puede quedar impreso."
          >
            <input
              id="qr-codigo"
              required
              maxLength={30}
              pattern="[a-zA-Z0-9_\-]+"
              placeholder="folleto-verano"
              value={datos.codigo}
              onChange={(e) => setDatos({ ...datos, codigo: e.target.value })}
              className={ESTILO_DE_CAMPO}
            />
          </Campo>
        )}
        {datos.codigo.trim() && (
          <p className="text-sm text-suave">
            Link: <span className="break-all text-oro-claro">{urlDeCodigo(datos.codigo.trim().toLowerCase())}</span>
          </p>
        )}

        <Campo id="qr-descripcion" etiqueta="Dónde lo usás" opcional ayuda='Es el nombre que vas a ver en Tráfico: "Sticker de alarmas", "Folletos del barrio".'>
          <input
            id="qr-descripcion"
            maxLength={120}
            value={datos.descripcion}
            onChange={(e) => setDatos({ ...datos, descripcion: e.target.value })}
            className={ESTILO_DE_CAMPO}
          />
        </Campo>

        <fieldset>
          <legend className="text-sm font-semibold">A dónde lleva</legend>
          <div className="mt-2 flex flex-wrap gap-2">
            {(
              [
                ["pagina", "Una página de la tienda"],
                ["whatsapp", "Un chat de WhatsApp"],
              ] as const
            ).map(([valor, texto]) => (
              <button
                key={valor}
                type="button"
                aria-pressed={tipo === valor}
                onClick={() => setTipo(valor)}
                className={`rounded-full border px-4 py-2 text-sm ${tipo === valor ? "border-oro bg-oro font-semibold text-negro" : "border-borde hover:border-oro"}`}
              >
                {texto}
              </button>
            ))}
          </div>
        </fieldset>

        {tipo === "pagina" ? (
          <Campo
            id="qr-destino"
            etiqueta="Página"
            ayuda='"/" es el inicio. Otros: "/productos?categoria=camaras", "/arma-tu-pc", "/desarrollo-de-software". También podés pegar el link completo de la tienda.'
          >
            <input
              id="qr-destino"
              required
              maxLength={300}
              value={datos.destino}
              onChange={(e) => setDatos({ ...datos, destino: e.target.value })}
              className={ESTILO_DE_CAMPO}
            />
          </Campo>
        ) : (
          <>
            <Campo id="qr-numero" etiqueta="Número de WhatsApp" ayuda="Con característica: 341 784-7613.">
              <input
                id="qr-numero"
                required
                inputMode="tel"
                maxLength={20}
                value={chat.numero.startsWith("549") ? numeroVisible(chat.numero) : chat.numero}
                onChange={(e) => setChat({ ...chat, numero: e.target.value })}
                className={ESTILO_DE_CAMPO}
              />
            </Campo>
            <Campo id="qr-mensaje" etiqueta="Mensaje ya escrito" opcional ayuda="La persona lo ve escrito en el chat y solo toca enviar (lo puede cambiar).">
              <textarea
                id="qr-mensaje"
                rows={3}
                maxLength={250}
                value={chat.mensaje}
                onChange={(e) => setChat({ ...chat, mensaje: e.target.value })}
                className={ESTILO_DE_CAMPO}
              />
            </Campo>
          </>
        )}

        <div className="flex justify-end gap-3 pt-2">
          <button type="button" onClick={alCerrar} className="px-4 py-2 text-sm text-suave hover:text-principal">
            Cancelar
          </button>
          <button type="submit" disabled={ocupado} className="boton-oro rounded-full px-5 py-2.5 font-semibold hover:brightness-110 disabled:opacity-50">
            {ocupado ? "Guardando…" : "Guardar"}
          </button>
        </div>
      </form>
    </Dialogo>
  );
}
