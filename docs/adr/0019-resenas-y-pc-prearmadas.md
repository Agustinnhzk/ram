# ADR-019: Reseñas en el inicio y PC prearmadas editables

- **Estado:** Aceptada
- **Fecha:** 2026-11-26

## Contexto

Dos cosas de la tienda estaban fijas en el código:

- Las tres PC prearmadas de Armá tu PC ("Oficina y estudio", "Gamer inicial", "Gamer avanzada") apuntaban a
  componentes de ejemplo que en producción no existen: se veían con las piezas vacías y en $ 0.
- No había dónde mostrar lo que dicen los clientes. Las reseñas de Google son lo que más confianza da a alguien
  que no nos conoce, y conviene pedirlas en cada trabajo.

## Decisión

**PC prearmadas en la base** (`modelos_de_pc`, V17), dentro del módulo de catálogo: son combinaciones de sus
componentes. Una columna por pieza que apunta al producto; la GPU vacía significa "gráficos del procesador".
Los tres modelos de RAM se crean en la migración y desde el sistema se cambian el nombre, el texto y las piezas
(solo el Dueño). El backend revisa que cada pieza sea un componente de ese tipo; la compatibilidad entre piezas la
sigue revisando la tienda en el resumen. Un modelo sin piezas no se muestra en la tienda.

**Reseñas cargadas a mano**, en un módulo propio (`resenas`, V18). Se copian desde Google y se elige cuáles se
publican; el inicio muestra las 6 más nuevas. Se descartó traerlas solas con la API de Google Places:
pide una cuenta de Google Cloud con tarjeta y una clave, y devuelve como mucho 5 reseñas elegidas por Google.

**No se declaran como datos estructurados** (`aggregateRating`): Google no muestra estrellas que un negocio
publica sobre sí mismo. Las estrellas en el buscador salen del Perfil de Empresa.

**Para pedir reseñas**, el link de "Pedir reseñas" del Perfil de Empresa va en los datos del taller (web), con su
QR (`public/marca/qr-resena.svg`) al final de Servicios y como link en el bloque de reseñas del inicio.

## Consecuencias

- Las reseñas hay que cargarlas a mano, y que lo que dice la tienda coincida con Google depende de copiarlas bien.
- Si cambia el link de reseñas, hay que generar el QR de nuevo.
- Cuando la plataforma tenga varios talleres, cada taller nuevo necesita sus modelos de PC (hoy solo los tiene RAM).
