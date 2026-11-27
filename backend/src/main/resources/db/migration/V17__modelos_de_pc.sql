-- Las PC prearmadas de Armá tu PC ("Oficina y estudio", "Gamer inicial"...), editables desde el sistema (ADR-019).
-- Hasta ahora estaban fijas en el código de la tienda, con componentes de ejemplo que en producción no existen.
--
-- Una columna por pieza, apuntando al producto (que tiene que ser un componente de ese tipo: lo revisa el backend).
-- gpu_id vacío = la PC usa los gráficos del procesador. Si un producto se borra, la pieza queda vacía.

CREATE TABLE modelos_de_pc (
    id                 UUID          PRIMARY KEY,
    taller_id          UUID          NOT NULL REFERENCES talleres (id),
    -- Fijo: no cambia aunque cambie el nombre.
    slug               VARCHAR(40)   NOT NULL,
    -- El orden en que se muestran (0 = el primero).
    posicion           INT           NOT NULL CHECK (posicion >= 0),
    nombre             VARCHAR(60)   NOT NULL,
    descripcion        VARCHAR(300)  NOT NULL,
    cpu_id             UUID          REFERENCES productos (id) ON DELETE SET NULL,
    mother_id          UUID          REFERENCES productos (id) ON DELETE SET NULL,
    ram_id             UUID          REFERENCES productos (id) ON DELETE SET NULL,
    gpu_id             UUID          REFERENCES productos (id) ON DELETE SET NULL,
    almacenamiento_id  UUID          REFERENCES productos (id) ON DELETE SET NULL,
    fuente_id          UUID          REFERENCES productos (id) ON DELETE SET NULL,
    gabinete_id        UUID          REFERENCES productos (id) ON DELETE SET NULL,
    CONSTRAINT uq_modelos_de_pc_slug UNIQUE (taller_id, slug)
);

-- Los tres de RAM, con los mismos nombres que tenía la tienda y sin piezas: se eligen desde el sistema.
-- Sin piezas, la tienda no los muestra (no aparece una PC en $ 0).
INSERT INTO modelos_de_pc (id, taller_id, slug, posicion, nombre, descripcion) VALUES
    ('3b0c6a52-9f1e-4d0a-8a3e-1c2d00000001', '00000000-0000-0000-0000-000000000001', 'oficina', 0,
     'Oficina y estudio', 'Para trabajar, estudiar y navegar sin trabas. Sin placa de video: usa los gráficos del procesador.'),
    ('3b0c6a52-9f1e-4d0a-8a3e-1c2d00000002', '00000000-0000-0000-0000-000000000001', 'gamer-inicial', 1,
     'Gamer inicial', 'Para jugar en 1080p los juegos más populares.'),
    ('3b0c6a52-9f1e-4d0a-8a3e-1c2d00000003', '00000000-0000-0000-0000-000000000001', 'gamer-avanzada', 2,
     'Gamer avanzada', 'Para jugar en 1440p con todo al máximo, y para streaming o edición.');
