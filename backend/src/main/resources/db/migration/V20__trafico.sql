-- Medición de tráfico propia (ADR-021): de dónde llega la gente y cuántos consultan por WhatsApp.
-- Sin IP, sin user agent, sin cookies: un evento no dice quién fue, solo qué pasó, de dónde vino y cuándo.

CREATE TABLE eventos_de_trafico (
    id           UUID          PRIMARY KEY,
    taller_id    UUID          NOT NULL REFERENCES talleres (id),
    tipo         VARCHAR(20)   NOT NULL CHECK (tipo IN ('VISITA', 'ESCANEO_QR', 'CLIC_WHATSAPP')),
    -- "google", "instagram", "directo", "wa", o el código del QR ("st-alarma").
    fuente       VARCHAR(40)   NOT NULL,
    -- La ruta, sin parámetros: "/productos/kit-4-camaras".
    pagina       VARCHAR(200)  NOT NULL,
    ocurrido_en  TIMESTAMPTZ   NOT NULL
);

CREATE INDEX ix_eventos_de_trafico_taller_fecha ON eventos_de_trafico (taller_id, ocurrido_en);

-- Los QR y links cortos: https://DOMINIO/q/{codigo} → destino (302, así el destino se cambia sin reimprimir).
CREATE TABLE codigos_qr (
    id           UUID          PRIMARY KEY,
    taller_id    UUID          NOT NULL REFERENCES talleres (id),
    codigo       VARCHAR(30)   NOT NULL,
    descripcion  VARCHAR(120)  NOT NULL DEFAULT '',
    -- Una ruta de la propia web o un chat de WhatsApp (wa.me). Nunca otro sitio: lo valida el backend.
    destino      VARCHAR(500)  NOT NULL DEFAULT '/',
    creado_en    TIMESTAMPTZ   NOT NULL,
    CONSTRAINT uq_codigos_qr_taller_codigo UNIQUE (taller_id, codigo)
);

-- Los de RAM, que ya están impresos o diseñados: /q/{codigo} no puede cambiar. El destino sí, desde el sistema.
-- "blanco" (el folleto en blanco y negro) abre WhatsApp con el mensaje escrito.
INSERT INTO codigos_qr (id, taller_id, codigo, descripcion, destino, creado_en) VALUES
    ('5c1d7e2a-0b4f-4e8a-9d61-7a2b00000001', '00000000-0000-0000-0000-000000000001', 'blanco',    'Folleto en blanco y negro',
     'https://wa.me/5493417847613?text=%C2%A1Hola!%20Vi%20el%20folleto%20de%20RAM%20y%20quiero%20consultar%20por...', now()),
    ('5c1d7e2a-0b4f-4e8a-9d61-7a2b00000002', '00000000-0000-0000-0000-000000000001', 'mostrador', 'Cartel del mostrador',          '/', now()),
    ('5c1d7e2a-0b4f-4e8a-9d61-7a2b00000003', '00000000-0000-0000-0000-000000000001', 'st-alarma', 'Sticker de alarmas',            '/', now()),
    ('5c1d7e2a-0b4f-4e8a-9d61-7a2b00000004', '00000000-0000-0000-0000-000000000001', 'st-promo',  'Sticker de promoción',          '/', now()),
    ('5c1d7e2a-0b4f-4e8a-9d61-7a2b00000005', '00000000-0000-0000-0000-000000000001', 'ig',        'Link de la bio de Instagram',   '/', now()),
    ('5c1d7e2a-0b4f-4e8a-9d61-7a2b00000006', '00000000-0000-0000-0000-000000000001', 'wa',        'Perfil, estados y catálogo de WhatsApp', '/', now());
