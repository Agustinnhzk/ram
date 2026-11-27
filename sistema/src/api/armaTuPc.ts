import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { pedir } from "./cliente";

/** Las PC prearmadas de Armá tu PC (ADR-019). Ver ModelosDePcController. */

/** Los tipos de pieza como los usa la API de modelos: en minúsculas, en el orden de Armá tu PC. */
export const PIEZAS = ["cpu", "mother", "ram", "gpu", "almacenamiento", "fuente", "gabinete"] as const;
export type Pieza = (typeof PIEZAS)[number];

export const NOMBRE_DE_PIEZA: Record<Pieza, string> = {
  cpu: "Procesador",
  mother: "Mother",
  ram: "Memoria RAM",
  gpu: "Placa de video",
  almacenamiento: "Almacenamiento",
  fuente: "Fuente",
  gabinete: "Gabinete",
};

export type ModeloDePc = {
  slug: string;
  nombre: string;
  descripcion: string;
  /** El id del producto elegido para cada pieza. Una pieza vacía no viene; sin "gpu", usa los gráficos del procesador. */
  componentes: Partial<Record<Pieza, string>>;
};

export type FichaDeModelo = {
  nombre: string;
  descripcion: string;
  /** null = vacía (en la GPU: gráficos del procesador). */
  piezas: Record<Pieza, string | null>;
};

const MODELOS = ["modelos-de-pc"] as const;

export function useModelosDePc() {
  return useQuery({ queryKey: MODELOS, queryFn: () => pedir<ModeloDePc[]>("GET", "/api/sistema/modelos-de-pc") });
}

export function useEditarModeloDePc(slug: string) {
  const consultas = useQueryClient();
  return useMutation({
    mutationFn: (ficha: FichaDeModelo) => pedir<void>("PUT", `/api/sistema/modelos-de-pc/${slug}`, ficha),
    onSuccess: () => consultas.invalidateQueries({ queryKey: MODELOS }),
  });
}
