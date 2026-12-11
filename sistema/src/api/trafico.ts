import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { pedir } from "./cliente";

/** Medición de tráfico propia y códigos QR (ADR-021). Solo el dueño. Ver TraficoController. */

export type FilaDeTrafico = {
  /** "google", "instagram", "directo", "wa", o el código de un QR ("sticker"). El total se llama "total". */
  fuente: string;
  visitas: number;
  escaneos: number;
  clicsWhatsapp: number;
  /** visitas + escaneos */
  llegadas: number;
  /** % de las llegadas que tocaron WhatsApp, con un decimal. */
  conversion: number;
};

export type ResumenDeTrafico = { fuentes: FilaDeTrafico[]; total: FilaDeTrafico };

export type CodigoQr = {
  codigo: string;
  descripcion: string;
  /** Una ruta de la tienda: "/", "/productos?categoria=camaras". */
  destino: string;
};

/** desde y hasta: "2026-11-01", días de Argentina, los dos incluidos. */
export function useResumenDeTrafico(desde: string, hasta: string) {
  return useQuery({
    queryKey: ["trafico", desde, hasta],
    queryFn: () => pedir<ResumenDeTrafico>("GET", `/api/sistema/trafico/resumen?desde=${desde}&hasta=${hasta}`),
    enabled: Boolean(desde && hasta && desde <= hasta),
  });
}

const CODIGOS = ["codigos-qr"] as const;

export function useCodigosQr() {
  return useQuery({ queryKey: CODIGOS, queryFn: () => pedir<CodigoQr[]>("GET", "/api/sistema/trafico/codigos-qr") });
}

export function useAccionesDeCodigosQr() {
  const consultas = useQueryClient();
  const invalidar = () => consultas.invalidateQueries({ queryKey: CODIGOS });
  return {
    crear: useMutation({ mutationFn: (codigo: CodigoQr) => pedir<{ codigo: string }>("POST", "/api/sistema/trafico/codigos-qr", codigo), onSuccess: invalidar }),
    editar: useMutation({
      mutationFn: ({ codigo, descripcion, destino }: CodigoQr) =>
        pedir<void>("PUT", `/api/sistema/trafico/codigos-qr/${encodeURIComponent(codigo)}`, { codigo, descripcion, destino }),
      onSuccess: invalidar,
    }),
  };
}
