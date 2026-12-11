-- Proyectos de software (ADR-022): el portfolio de desarrollo que se publica en /desarrollo-de-software.
-- Como los trabajos realizados (V15), pero de software. Se cargan a mano desde el sistema.

CREATE TABLE proyectos (
    id              UUID           PRIMARY KEY,
    taller_id       UUID           NOT NULL REFERENCES talleres (id),
    -- La parte de la URL: /desarrollo-de-software/sistema-de-turnos-para-un-consultorio. No cambia al editar.
    slug            VARCHAR(100)   NOT NULL,
    tipo            VARCHAR(20)    NOT NULL CHECK (tipo IN ('SITIO_WEB', 'TIENDA_ONLINE', 'SISTEMA_DE_GESTION', 'PUNTO_DE_VENTA',
                                                            'TURNOS', 'APP', 'OTRO')),
    titulo          VARCHAR(120)   NOT NULL,
    -- El cliente o su rubro, como se quiera mostrar. Opcional.
    cliente         VARCHAR(80),
    -- Una o dos oraciones: la tarjeta y la descripción para Google.
    resumen         VARCHAR(220)   NOT NULL,
    desafio         VARCHAR(1500)  NOT NULL,
    solucion        VARCHAR(1500)  NOT NULL,
    resultado       VARCHAR(1500),
    -- "Next.js,Spring Boot" (sin comas adentro de cada una: lo valida el backend).
    tecnologias     VARCHAR(400)   NOT NULL DEFAULT '',
    -- El sitio funcionando, si es web y el cliente quiere que se vea.
    enlace          VARCHAR(300),
    video           VARCHAR(200),
    fecha           DATE           NOT NULL,
    -- El cliente aceptó que se publique. Sin esto no se puede publicar.
    consentimiento  BOOLEAN        NOT NULL DEFAULT FALSE,
    publicado       BOOLEAN        NOT NULL DEFAULT FALSE,
    creado_en       TIMESTAMPTZ    NOT NULL,
    CONSTRAINT uq_proyectos_slug UNIQUE (taller_id, slug),
    CONSTRAINT ck_proyectos_publicado_con_permiso CHECK (NOT publicado OR consentimiento)
);

CREATE INDEX ix_proyectos_taller_fecha ON proyectos (taller_id, fecha DESC);

-- Fotos (capturas de pantalla): como las de trabajos, los datos por un lado y los bytes por otro.
CREATE TABLE fotos_proyectos (
    id           UUID         PRIMARY KEY,
    taller_id    UUID         NOT NULL REFERENCES talleres (id),
    proyecto_id  UUID         NOT NULL REFERENCES proyectos (id),
    -- 0 = la principal.
    posicion     INT          NOT NULL CHECK (posicion >= 0),
    ancho        INT          NOT NULL,
    alto         INT          NOT NULL,
    subida_en    TIMESTAMPTZ  NOT NULL
);

CREATE INDEX ix_fotos_proyecto ON fotos_proyectos (taller_id, proyecto_id, posicion);

CREATE TABLE archivos_fotos_proyectos (
    foto_id    UUID   PRIMARY KEY REFERENCES fotos_proyectos (id),
    taller_id  UUID   NOT NULL REFERENCES talleres (id),
    grande     BYTEA  NOT NULL,
    chica      BYTEA  NOT NULL
);
