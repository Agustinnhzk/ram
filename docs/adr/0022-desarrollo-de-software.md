# ADR-022: Página de desarrollo de software con proyectos cargables

- **Estado:** Aceptada
- **Fecha:** 2026-12-10

## Contexto

RAM también desarrolla software (sitios, sistemas de gestión, cajas con lector de códigos, turnos, apps), pero en la
tienda era una línea al final de Servicios. Hace falta una página propia que explique qué se hace, que posicione en
Google ("desarrollo de software Rosario", "diseño web Rosario", "sistema de gestión a medida") y que muestre casos
reales, cargados desde el sistema como los trabajos realizados.

## Decisión

**Página `/desarrollo-de-software`**, en el menú al lado de Trabajos (siempre visible: tiene contenido aunque no haya
proyectos). Sigue la estructura de las páginas de estudios de desarrollo: propuesta y llamado a la acción, soluciones
(cada una con su ancla), proyectos, un caso propio ("esta misma web"), proceso, diferenciales, tecnologías, preguntas
frecuentes y cierre por WhatsApp. Los textos están en `web/src/lib/software.ts`.

- **SEO:** título y descripción propios, URL canónica, en el sitemap, y datos estructurados: `Service` con su
  catálogo de soluciones y el negocio como proveedor, `FAQPage` y la lista de proyectos (`ItemList`). Todo lo que dicen
  los datos estructurados también está escrito en la página.
- **Proyectos:** módulo nuevo `proyectos` (backend), con la misma forma que `trabajos` (ADR-018): título, tipo, cliente
  o rubro, resumen, lo que necesitaba, qué se hizo, resultado, tecnologías, link al sitio, video y hasta 8 fotos. Se
  publican solo con el permiso del cliente. Cada uno tiene su página `/desarrollo-de-software/{slug}` (CreativeWork).
- **Módulo aparte y no un tipo más de Trabajo:** un trabajo se define por el barrio (SEO local, sin calle ni altura) y
  un proyecto de software no; en cambio lleva tecnologías y link al sitio. Mezclarlos ensuciaba los dos.
- El link al sitio se valida (solo http/https con dominio, sin usuario ni clave) y se abre con `rel="noopener"`.

## Consecuencias

- La página y los proyectos se indexan por separado de la parte técnica de RAM, con su propio público.
- Los textos de la página se cambian en código; los proyectos, desde el sistema (Proyectos de software).
- El caso propio (esta web y el sistema) puede cargarse también como proyecto, con capturas.
