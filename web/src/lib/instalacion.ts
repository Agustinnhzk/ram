import type { Cuestionario } from "@/lib/api";

/**
 * Las preguntas de "Quiero la instalación" (ADR-020). Desde el sistema se elige qué juego le toca a cada categoría;
 * los textos y las opciones se cambian acá. El cliente no está obligado a contestar todo: lo que deja vacío
 * no va en el mensaje.
 */

export type Pregunta =
  | { id: string; texto: string; tipo: "opciones"; opciones: string[] }
  | { id: string; texto: string; tipo: "numero"; minimo: number; maximo: number }
  | { id: string; texto: string; tipo: "texto"; ejemplo: string; largo?: "corto" | "largo" };

const LUGAR: Pregunta = { id: "lugar", texto: "¿Dónde es la instalación?", tipo: "opciones", opciones: ["Casa", "Departamento", "Local o empresa", "Otro"] };

const CAMARAS: Pregunta[] = [
  { id: "camaras", texto: "¿Cuántas cámaras?", tipo: "numero", minimo: 1, maximo: 64 },
  { id: "ubicacion", texto: "¿Dónde van las cámaras?", tipo: "opciones", opciones: ["Adentro", "Afuera", "Adentro y afuera"] },
  { id: "cableado", texto: "¿Ya hay cableado o cámaras viejas?", tipo: "opciones", opciones: ["Sí", "No, es desde cero", "No sé"] },
  { id: "celular", texto: "¿Las querés ver desde el celular?", tipo: "opciones", opciones: ["Sí", "No"] },
];

const ALARMAS: Pregunta[] = [
  { id: "aberturas", texto: "¿Cuántas puertas y ventanas dan a la calle o al patio?", tipo: "opciones", opciones: ["1 a 3", "4 a 6", "Más de 6"] },
  { id: "mascotas", texto: "¿Hay mascotas adentro?", tipo: "opciones", opciones: ["Sí", "No"] },
  { id: "monitoreo", texto: "¿Te interesa el monitoreo mensual?", tipo: "opciones", opciones: ["Sí", "No", "Quiero saber más"] },
];

const GENERAL: Pregunta[] = [{ id: "necesidad", texto: "¿Qué necesitás?", tipo: "texto", ejemplo: "Contanos en pocas palabras", largo: "largo" }];

const ZONA: Pregunta = { id: "zona", texto: "Barrio o localidad", tipo: "texto", ejemplo: "Por ejemplo: Fisherton, Funes" };
const COMENTARIO: Pregunta = { id: "comentario", texto: "¿Algo más que quieras contarnos?", tipo: "texto", ejemplo: "Opcional", largo: "largo" };

export function preguntasDe(cuestionario: Cuestionario): Pregunta[] {
  const propias = {
    CAMARAS,
    ALARMAS,
    CAMARAS_Y_ALARMAS: [...CAMARAS, ...ALARMAS],
    GENERAL,
  }[cuestionario];
  return [LUGAR, ...propias, ZONA, COMENTARIO];
}

/** "Kit 4 cámaras con DVR" → 4, para dejar contestado "¿Cuántas cámaras?". Si no dice, null. */
export function camarasDelNombre(nombre: string): number | null {
  const encontrado = /(\d{1,2})\s*c[aá]maras?/i.exec(nombre);
  return encontrado ? Number(encontrado[1]) : null;
}

/** El mensaje de WhatsApp: el producto, su link y lo que contestó, una línea por respuesta. */
export function mensajeDeInstalacion(producto: string, enlace: string, preguntas: Pregunta[], respuestas: Record<string, string>): string {
  const lineas = preguntas
    .filter((p) => respuestas[p.id]?.trim())
    .map((p) => `• ${p.texto.replace(/^¿|\?$/g, "")}: ${respuestas[p.id].trim()}`);
  return [`¡Hola! Quiero cotizar la instalación de *${producto}*.`, enlace, ...(lineas.length ? ["", ...lineas] : [])].join("\n");
}
