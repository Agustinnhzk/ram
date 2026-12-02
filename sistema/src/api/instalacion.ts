import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { pedir } from "./cliente";

/** "Quiero la instalación" (ADR-020): qué preguntas y qué precio de referencia por categoría. */

export type Cuestionario = "CAMARAS" | "ALARMAS" | "CAMARAS_Y_ALARMAS" | "GENERAL";

export const NOMBRE_DE_CUESTIONARIO: Record<Cuestionario, string> = {
  CAMARAS: "De cámaras",
  ALARMAS: "De alarmas",
  CAMARAS_Y_ALARMAS: "De cámaras y de alarmas",
  GENERAL: "Generales (qué necesita)",
};

export type InstalacionDeCategoria = {
  categoria: string;
  nombreCategoria: string;
  cuestionario: Cuestionario;
  /** "Instalación desde $ X". null = no se muestra precio. */
  desde: number | null;
};

const INSTALACIONES = ["instalacion-por-categoria"] as const;

export function useInstalaciones() {
  return useQuery({
    queryKey: INSTALACIONES,
    queryFn: () => pedir<InstalacionDeCategoria[]>("GET", "/api/sistema/instalacion-por-categoria"),
  });
}

export function useConfigurarInstalacion() {
  const consultas = useQueryClient();
  return useMutation({
    mutationFn: ({ categoria, cuestionario, desde }: { categoria: string; cuestionario: Cuestionario; desde: number | null }) =>
      pedir<void>("PUT", `/api/sistema/instalacion-por-categoria/${categoria}`, { cuestionario, desde }),
    onSuccess: () => consultas.invalidateQueries({ queryKey: INSTALACIONES }),
  });
}
