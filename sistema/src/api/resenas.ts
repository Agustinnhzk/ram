import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { pedir } from "./cliente";

/** Reseñas de clientes que se muestran en el inicio de la tienda (ADR-019). Ver ResenasController. */

export type DatosDeResena = {
  /** Como firmó el cliente: "Laura G." */
  autor: string;
  /** De 1 a 5. */
  estrellas: number;
  texto: string;
  /** "2026-11-20" */
  fecha: string;
  /** Si se ve en la tienda. */
  publicada: boolean;
};

export type Resena = DatosDeResena & { id: string };

const RESENAS = ["resenas"] as const;

export function useResenas() {
  return useQuery({ queryKey: RESENAS, queryFn: () => pedir<Resena[]>("GET", "/api/sistema/resenas") });
}

export function useAccionesDeResenas() {
  const consultas = useQueryClient();
  const invalidar = () => consultas.invalidateQueries({ queryKey: RESENAS });
  return {
    crear: useMutation({ mutationFn: (datos: DatosDeResena) => pedir<{ id: string }>("POST", "/api/sistema/resenas", datos), onSuccess: invalidar }),
    editar: useMutation({
      mutationFn: ({ id, datos }: { id: string; datos: DatosDeResena }) => pedir<void>("PUT", `/api/sistema/resenas/${id}`, datos),
      onSuccess: invalidar,
    }),
    borrar: useMutation({ mutationFn: (id: string) => pedir<void>("DELETE", `/api/sistema/resenas/${id}`), onSuccess: invalidar }),
  };
}
