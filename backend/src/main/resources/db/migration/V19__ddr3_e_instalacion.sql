-- 1) DDR3 como tipo de memoria de mothers y RAM (equipos reacondicionados y armados con piezas usadas).
--    La columna ya admite 4 caracteres: solo se amplía la regla. El nombre de la restricción es el que puso
--    PostgreSQL al crear la tabla en V6 (no tenía nombre propio).
ALTER TABLE productos DROP CONSTRAINT productos_tipo_ram_check;
ALTER TABLE productos ADD CONSTRAINT productos_tipo_ram_check CHECK (tipo_ram IN ('DDR3', 'DDR4', 'DDR5'));

-- 2) "Quiero la instalación" (ADR-020): por cada categoría que se instala a domicilio, qué preguntas se le hacen
--    al cliente para cotizar por WhatsApp y, si el taller quiere, un precio de referencia ("desde $ X").
--    Tabla aparte de categorias para no cambiar lo que ya usan otros módulos.
CREATE TABLE instalacion_por_categoria (
    categoria_id  UUID         PRIMARY KEY REFERENCES categorias (id) ON DELETE CASCADE,
    taller_id     UUID         NOT NULL REFERENCES talleres (id),
    cuestionario  VARCHAR(20)  NOT NULL CHECK (cuestionario IN ('CAMARAS', 'ALARMAS', 'CAMARAS_Y_ALARMAS', 'GENERAL')),
    -- En pesos, sin centavos. NULL = no se muestra ningún precio, solo las preguntas.
    desde         BIGINT       CHECK (desde >= 0)
);

-- Las categorías que ya existen y se instalan: las preguntas según el nombre (después se cambian desde el sistema).
INSERT INTO instalacion_por_categoria (categoria_id, taller_id, cuestionario)
SELECT id, taller_id,
       CASE
           WHEN (slug LIKE '%camara%' OR slug LIKE '%cctv%') AND slug LIKE '%alarma%' THEN 'CAMARAS_Y_ALARMAS'
           WHEN slug LIKE '%camara%' OR slug LIKE '%cctv%' THEN 'CAMARAS'
           WHEN slug LIKE '%alarma%' THEN 'ALARMAS'
           ELSE 'GENERAL'
       END
FROM categorias
WHERE con_instalacion;
