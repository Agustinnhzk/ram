import type { ComponentType } from "react";
import {
  IconoCalendario,
  IconoCarrito,
  IconoCelular,
  IconoCodigoDeBarras,
  IconoConexion,
  IconoMonitoreo,
  IconoNavegador,
  IconoNube,
  IconoPersonas,
  IconoTablero,
} from "@/components/Iconos";
import type { TipoDeProyecto } from "@/lib/api";

/**
 * El contenido de /desarrollo-de-software (ADR-022). Los textos viven acá para cambiarlos sin tocar la página.
 * Los proyectos, en cambio, se cargan desde el sistema.
 */

type Icono = ComponentType<{ className?: string }>;

export type Solucion = {
  /** El ancla: /desarrollo-de-software#punto-de-venta */
  id: string;
  titulo: string;
  texto: string;
  incluye: string[];
  Icono: Icono;
};

export const SOLUCIONES: Solucion[] = [
  {
    id: "diseno-web",
    titulo: "Diseño y desarrollo web",
    texto: "Sitios institucionales y landing pages rápidos, pensados para el celular y preparados para aparecer en Google.",
    incluye: ["Diseño a medida, sin plantillas", "Optimizado para Google (SEO)", "Textos e imágenes editables"],
    Icono: IconoNavegador,
  },
  {
    id: "tiendas-online",
    titulo: "Tiendas online",
    texto: "Tu catálogo en internet, con carrito, stock al día y pedidos que te llegan ordenados.",
    incluye: ["Catálogo con filtros y buscador", "Pagos con Mercado Pago o transferencia", "Stock y pedidos en un panel"],
    Icono: IconoCarrito,
  },
  {
    id: "sistemas-de-gestion",
    titulo: "Sistemas de gestión a medida",
    texto: "Clientes, stock, órdenes de trabajo y presupuestos en un solo lugar, adaptado a cómo trabaja tu negocio.",
    incluye: ["Usuarios con permisos por rol", "Reportes y exportación a Excel", "Funciona en la compu y en el celular"],
    Icono: IconoTablero,
  },
  {
    id: "punto-de-venta",
    titulo: "Punto de venta con lector de códigos",
    texto:
      "Escaneás el producto con la pistola lectora y aparece el precio al instante. Sin lector, lo buscás por código o por nombre.",
    incluye: ["Lectores de código de barras USB", "Stock que se descuenta solo", "Cierre de caja y ventas del día"],
    Icono: IconoCodigoDeBarras,
  },
  {
    id: "turnos-online",
    titulo: "Turnos online",
    texto: "Una agenda donde tus clientes reservan solos, para consultorios, estéticas, talleres y estudios.",
    incluye: ["Reserva desde el celular, las 24 h", "Recordatorios automáticos", "Horarios, servicios y profesionales"],
    Icono: IconoCalendario,
  },
  {
    id: "crm",
    titulo: "CRM y seguimiento de clientes",
    texto: "Cada consulta, presupuesto y venta registrada, para no perder clientes ni olvidarte de un seguimiento.",
    incluye: ["Embudo de ventas por etapas", "Historial de cada cliente", "Recordatorios de seguimiento"],
    Icono: IconoPersonas,
  },
  {
    id: "apps-y-monitoreo",
    titulo: "Apps y paneles de monitoreo",
    texto: "Aplicaciones para el celular y tableros en tiempo real para ver cómo va tu negocio o tus equipos.",
    incluye: ["Apps para Android", "Tableros con gráficos en vivo", "Alertas cuando algo falla"],
    Icono: IconoMonitoreo,
  },
  {
    id: "integraciones",
    titulo: "Backend, APIs e integraciones",
    texto: "Conectamos tus sistemas entre sí y con otros servicios, y automatizamos tareas que hoy hacés a mano.",
    incluye: ["APIs a medida", "Integraciones con Mercado Pago y WhatsApp", "De planillas de Excel a un sistema"],
    Icono: IconoConexion,
  },
  {
    id: "nube-y-mantenimiento",
    titulo: "Publicación y mantenimiento",
    texto: "Lo dejamos funcionando en internet con dominio, HTTPS y copias de seguridad, y lo mantenemos al día.",
    incluye: ["Dominio, hosting y HTTPS", "Copias de seguridad diarias", "Soporte y mejoras continuas"],
    Icono: IconoNube,
  },
];

export const PASOS: { titulo: string; texto: string }[] = [
  { titulo: "Charla inicial", texto: "Nos contás qué necesitás y cómo trabajás hoy. Sin costo y sin compromiso." },
  { titulo: "Propuesta", texto: "Te pasamos qué vamos a hacer, en cuánto tiempo y un presupuesto cerrado." },
  { titulo: "Diseño y desarrollo", texto: "Avanzamos por etapas y te mostramos cada avance para ajustar sobre la marcha." },
  { titulo: "Puesta en marcha", texto: "Lo publicamos, cargamos los datos iniciales y te enseñamos a usarlo." },
  { titulo: "Soporte", texto: "Seguimos cerca: respondemos dudas, corregimos lo que haga falta y sumamos mejoras." },
];

export const DIFERENCIALES: { titulo: string; texto: string }[] = [
  { titulo: "Hablás con quien programa", texto: "Sin intermediarios: la persona que te escucha es la que escribe el código." },
  { titulo: "Hecho a tu medida", texto: "El sistema se adapta a tu negocio, no al revés. Sin pagar por funciones que no usás." },
  { titulo: "Primero el celular", texto: "Todo se ve y se usa bien en el teléfono, que es desde donde entran tus clientes." },
  { titulo: "Pensado para Google", texto: "Sitios rápidos y bien estructurados, para que te encuentren cuando te buscan." },
  { titulo: "Tuyo de verdad", texto: "El dominio, los datos y el código quedan a tu nombre." },
  { titulo: "Cerca tuyo", texto: "Estamos en Rosario para reunirnos en persona, y trabajamos a distancia con todo el país." },
];

export const TECNOLOGIAS = ["Next.js", "React", "TypeScript", "Java", "Spring Boot", "Python", "FastAPI", "PostgreSQL", "Docker", "Android"];

export const PREGUNTAS: { pregunta: string; respuesta: string }[] = [
  {
    pregunta: "¿Cuánto cuesta un sitio web o un sistema?",
    respuesta:
      "Depende de lo que necesites: no es lo mismo una página institucional que una tienda o un sistema de gestión. Después de la charla inicial te pasamos un presupuesto cerrado, sin cargo y sin compromiso.",
  },
  {
    pregunta: "¿Cuánto tarda?",
    respuesta:
      "Una página institucional suele estar lista en pocas semanas. Un sistema a medida lleva más y lo dividimos en etapas, así empezás a usar lo más importante cuanto antes.",
  },
  {
    pregunta: "¿Puedo cambiar los textos, precios o fotos yo mismo?",
    respuesta: "Sí. Si lo necesitás, el sitio o el sistema incluye un panel para que cargues y edites tu información sin depender de nadie.",
  },
  {
    pregunta: "¿El punto de venta funciona con cualquier lector de códigos?",
    respuesta:
      "Funciona con los lectores USB comunes (la \"pistolita\"), que escriben el código como si fuera un teclado. Y si no tenés lector, buscás el producto por código o por nombre.",
  },
  {
    pregunta: "¿De quién es el sitio una vez terminado?",
    respuesta: "Tuyo. El dominio, los datos y el código quedan a tu nombre, y te damos los accesos.",
  },
  {
    pregunta: "¿Trabajan solo en Rosario?",
    respuesta: "Estamos en Rosario, pero trabajamos a distancia con clientes de todo el país y del exterior.",
  },
  {
    pregunta: "¿Qué pasa si después necesito cambios o algo falla?",
    respuesta: "Ofrecemos soporte y mantenimiento: corregimos errores, mantenemos todo actualizado y sumamos funciones cuando las necesites.",
  },
];

/** Cómo se nombra cada tipo de proyecto en la tienda. */
export const NOMBRE_DEL_PROYECTO: Record<TipoDeProyecto, string> = {
  "sitio-web": "Sitio web",
  "tienda-online": "Tienda online",
  "sistema-de-gestion": "Sistema de gestión",
  "punto-de-venta": "Punto de venta",
  turnos: "Turnos online",
  app: "App",
  otro: "Software a medida",
};

/** El ícono de cada tipo de proyecto (tarjetas sin foto). */
export const ICONO_DEL_PROYECTO: Record<TipoDeProyecto, Icono> = {
  "sitio-web": IconoNavegador,
  "tienda-online": IconoCarrito,
  "sistema-de-gestion": IconoTablero,
  "punto-de-venta": IconoCodigoDeBarras,
  turnos: IconoCalendario,
  app: IconoCelular,
  otro: IconoConexion,
};

/** "https://www.ejemplo.com.ar/inicio" → "ejemplo.com.ar", para mostrar el link. */
export function dominioDe(enlace: string): string {
  try {
    return new URL(enlace).hostname.replace(/^www\./, "");
  } catch {
    return enlace;
  }
}
