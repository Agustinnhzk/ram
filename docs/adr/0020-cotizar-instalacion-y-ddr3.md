# ADR-020: "Quiero la instalación" con preguntas, y DDR3

- **Estado:** Aceptada
- **Fecha:** 2026-12-02

## Contexto

Las cámaras y alarmas casi siempre se venden con instalación, pero el precio depende del lugar: cuántas cámaras,
adentro o afuera, si hay cableado, cuántas aberturas tiene una casa. Hasta ahora el producto solo decía "lo
instalamos" y el cliente escribía por WhatsApp sin datos, así que había que preguntarle todo de a una.

Además, Armá tu PC solo aceptaba memorias DDR4 y DDR5, y RAM vende equipos reacondicionados y armados con piezas DDR3.

## Decisión

**Botón "Quiero la instalación"** en los productos de categorías que se instalan a domicilio. Abre unas preguntas
cortas (casi todas con opciones para tocar, ninguna obligatoria) y después WhatsApp con el producto, su link y
las respuestas ya escritas. El precio se pasa por WhatsApp.

- **Las preguntas, estandarizadas por tipo**: cámaras, alarmas, las dos juntas o generales. Los textos viven en la
  tienda (`web/src/lib/instalacion.ts`); desde el sistema (Precios) se elige qué juego le toca a cada categoría.
- **Un precio de referencia opcional por categoría** ("Instalación desde $ X"). Vacío = no se muestra.
- Se descartó un **precio fijo de instalación**: cambia demasiado según el lugar, y un número equivocado o espanta
  o compromete.
- Se guarda en una tabla aparte (`instalacion_por_categoria`, V19) para no cambiar `categorias`, que usan otros
  módulos. Las categorías que ya existían se configuraron según su nombre en la migración; una nueva sin configurar
  usa las preguntas generales.
- "Kit 4 cámaras" deja contestado "¿Cuántas cámaras?" con 4.

**DDR3** se suma a los tipos de memoria de mothers y RAM (V19 amplía la regla de la base). La compatibilidad de
Armá tu PC no cambia: una mother DDR3 solo muestra memorias DDR3.

## Consecuencias

- Cambiar una pregunta es tocar código (es poco frecuente); elegir qué preguntas lleva cada categoría o el precio
  de referencia, no.
- La cotización sigue siendo manual, por WhatsApp, pero llega con los datos para responderla en un mensaje.
