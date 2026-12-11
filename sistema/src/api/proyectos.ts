import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { enviarFormulario, pedir } from "./cliente";

/** Proyectos de software que se publican en la tienda (/desarrollo-de-software). ADR-022. */

export type TipoDeProyecto = "SITIO_WEB" | "TIENDA_ONLINE" | "SISTEMA_DE_GESTION" | "PUNTO_DE_VENTA" | "TURNOS" | "APP" | "OTRO";

export type DatosDeProyecto = {
  tipo: TipoDeProyecto;
  titulo: string;
  /** El cliente o su rubro, como se quiera mostrar. */
  cliente: string | null;
  /** Una o dos oraciones: la tarjeta y Google. */
  resumen: string;
  desafio: string;
  solucion: string;
  resultado: string | null;
  tecnologias: string[];
  /** El sitio funcionando, o null. */
  enlace: string | null;
  /** Un reel de Instagram o un video de YouTube, o null. El backend lo guarda limpio. */
  video: string | null;
  /** "2026-12-10" */
  fecha: string;
  consentimiento: boolean;
  publicado: boolean;
};

export type Proyecto = DatosDeProyecto & {
  id: string;
  slug: string;
  miniatura: string | null;
  fotos: { id: string; url: string }[];
};

const PROYECTOS = ["proyectos"] as const;

export function useProyectos() {
  return useQuery({ queryKey: [...PROYECTOS, "lista"], queryFn: () => pedir<Proyecto[]>("GET", "/api/sistema/proyectos") });
}

export function useProyecto(id: string | undefined) {
  return useQuery({
    queryKey: [...PROYECTOS, "detalle", id],
    queryFn: () => pedir<Proyecto>("GET", `/api/sistema/proyectos/${id}`),
    enabled: !!id,
  });
}

function useInvalidar() {
  const consultas = useQueryClient();
  return () => consultas.invalidateQueries({ queryKey: PROYECTOS });
}

export function useCrearProyecto() {
  const invalidar = useInvalidar();
  return useMutation({
    mutationFn: (datos: DatosDeProyecto) => pedir<{ id: string }>("POST", "/api/sistema/proyectos", datos),
    onSuccess: invalidar,
  });
}

export function useEditarProyecto(id: string) {
  const invalidar = useInvalidar();
  return useMutation({
    mutationFn: (datos: DatosDeProyecto) => pedir<void>("PUT", `/api/sistema/proyectos/${id}`, datos),
    onSuccess: invalidar,
  });
}

export function useBorrarProyecto(id: string) {
  const invalidar = useInvalidar();
  return useMutation({ mutationFn: () => pedir<void>("DELETE", `/api/sistema/proyectos/${id}`), onSuccess: invalidar });
}

export function useFotosDelProyecto(id: string) {
  const invalidar = useInvalidar();
  const subir = useMutation({
    mutationFn: (archivo: File) => {
      const formulario = new FormData();
      formulario.append("foto", archivo);
      return enviarFormulario<{ id: string }>("POST", `/api/sistema/proyectos/${id}/fotos`, formulario);
    },
    onSuccess: invalidar,
  });
  const borrar = useMutation({
    mutationFn: (foto: string) => pedir<void>("DELETE", `/api/sistema/proyectos/${id}/fotos/${foto}`),
    onSuccess: invalidar,
  });
  const ordenar = useMutation({
    mutationFn: (orden: string[]) => pedir<void>("PUT", `/api/sistema/proyectos/${id}/fotos`, { orden }),
    onSuccess: invalidar,
  });
  return { subir, borrar, ordenar };
}

export const NOMBRE_DEL_TIPO_DE_PROYECTO: Record<TipoDeProyecto, string> = {
  SITIO_WEB: "Sitio web",
  TIENDA_ONLINE: "Tienda online",
  SISTEMA_DE_GESTION: "Sistema de gestión",
  PUNTO_DE_VENTA: "Punto de venta",
  TURNOS: "Turnos online",
  APP: "App",
  OTRO: "Otro",
};
