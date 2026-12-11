"use client";

import { useEffect } from "react";
import { CLAVE_DE_SESION, esBot, esLinkDeWhatsApp, llegada, sinParametrosPropios } from "@/lib/trafico";

/**
 * Cuenta las visitas (una por sesión, con su fuente) y los clics a WhatsApp (ADR-021). No dibuja nada.
 * Sin cookies ni datos personales; los eventos van a nuestro propio backend, a nadie más.
 */
export function MedidorDeTrafico() {
  useEffect(() => {
    if (esBot(navigator.userAgent, navigator.webdriver === true)) return;

    let fuente = leer();
    if (!fuente) {
      const nueva = llegada(new URLSearchParams(location.search), document.referrer, location.hostname);
      fuente = nueva.fuente;
      guardar(fuente);
      if (nueva.contarVisita) enviar("VISITA", fuente, location.pathname);
    }
    // ?qr= y ?ref= ya cumplieron: afuera, así si copia el link no se lleva la fuente.
    const limpia = sinParametrosPropios(new URL(location.href));
    if (limpia) history.replaceState(history.state, "", limpia);

    const alTocar = (evento: MouseEvent) => {
      const link = (evento.target as Element | null)?.closest?.("a[href]");
      if (link instanceof HTMLAnchorElement && esLinkDeWhatsApp(link.href)) {
        enviar("CLIC_WHATSAPP", leer() ?? fuente, location.pathname);
      }
    };
    // En captura: cuenta aunque el link frene la propagación del clic. auxclick = clic con la ruedita.
    document.addEventListener("click", alTocar, true);
    document.addEventListener("auxclick", alTocar, true);
    return () => {
      document.removeEventListener("click", alTocar, true);
      document.removeEventListener("auxclick", alTocar, true);
    };
  }, []);

  return null;
}

function leer(): string | null {
  try {
    return sessionStorage.getItem(CLAVE_DE_SESION);
  } catch {
    return null;
  }
}

function guardar(fuente: string) {
  try {
    sessionStorage.setItem(CLAVE_DE_SESION, fuente);
  } catch {
    /* sin sessionStorage (modo privado estricto): cada página cuenta como llegada, no pasa nada grave */
  }
}

/** sendBeacon: sale aunque la página se esté yendo (el clic a WhatsApp abre otra app). */
function enviar(tipo: "VISITA" | "CLIC_WHATSAPP", fuente: string, pagina: string) {
  const cuerpo = JSON.stringify({ tipo, fuente, pagina });
  try {
    if (navigator.sendBeacon?.("/api/publico/trafico/eventos", new Blob([cuerpo], { type: "application/json" }))) return;
  } catch {
    /* sigue con fetch */
  }
  fetch("/api/publico/trafico/eventos", { method: "POST", body: cuerpo, headers: { "Content-Type": "application/json" }, keepalive: true }).catch(() => {});
}
