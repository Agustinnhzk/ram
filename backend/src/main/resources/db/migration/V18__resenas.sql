-- Reseñas de clientes para mostrar en el inicio de la tienda (ADR-019). Se cargan a mano desde el sistema,
-- copiando las que los clientes dejan en Google, y se elige cuáles se publican.

CREATE TABLE resenas (
    id          UUID           PRIMARY KEY,
    taller_id   UUID           NOT NULL REFERENCES talleres (id),
    -- Como firmó el cliente ("Laura G."). Mejor nombre y la inicial del apellido.
    autor       VARCHAR(60)    NOT NULL,
    estrellas   INT            NOT NULL CHECK (estrellas BETWEEN 1 AND 5),
    texto       VARCHAR(1000)  NOT NULL,
    -- Cuándo la escribió.
    fecha       DATE           NOT NULL,
    publicada   BOOLEAN        NOT NULL DEFAULT TRUE,
    creada_en   TIMESTAMPTZ    NOT NULL
);

CREATE INDEX ix_resenas_taller_fecha ON resenas (taller_id, fecha DESC);
