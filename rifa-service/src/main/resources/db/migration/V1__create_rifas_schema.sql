-- ========================================================
-- RifasDUOC - Schema inicial
-- Flyway migration V1
-- ========================================================

CREATE TABLE IF NOT EXISTS rifas (
    id               BIGSERIAL PRIMARY KEY,
    nombre           VARCHAR(100)   NOT NULL,
    descripcion      VARCHAR(500),
    precio_ticket    NUMERIC(10,2)  NOT NULL,
    total_tickets    INTEGER        NOT NULL,
    tickets_vendidos INTEGER        NOT NULL DEFAULT 0,
    estado           VARCHAR(20)    NOT NULL DEFAULT 'BORRADOR',
    tipo             VARCHAR(20)    NOT NULL DEFAULT 'SIMPLE',
    fecha_sorteo     TIMESTAMP,
    imagen_url       VARCHAR(500),
    created_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS tickets (
    id              BIGSERIAL PRIMARY KEY,
    numero_ticket   INTEGER      NOT NULL,
    usuario_id      BIGINT       NOT NULL,
    usuario_nombre  VARCHAR(150),
    rifa_id         BIGINT       NOT NULL REFERENCES rifas(id) ON DELETE CASCADE,
    es_ganador      BOOLEAN      NOT NULL DEFAULT FALSE,
    comprado_en     TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE (rifa_id, numero_ticket)
);

CREATE TABLE IF NOT EXISTS premios (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(100)  NOT NULL,
    descripcion        VARCHAR(300),
    valor              NUMERIC(10,2),
    imagen_url         VARCHAR(500),
    orden              INTEGER       NOT NULL DEFAULT 1,
    rifa_id            BIGINT        NOT NULL REFERENCES rifas(id) ON DELETE CASCADE,
    ticket_ganador_id  BIGINT        REFERENCES tickets(id)
);

-- Índices para mejorar performance de consultas frecuentes
CREATE INDEX idx_rifas_estado ON rifas(estado);
CREATE INDEX idx_tickets_rifa_id ON tickets(rifa_id);
CREATE INDEX idx_tickets_usuario_id ON tickets(usuario_id);
CREATE INDEX idx_premios_rifa_id ON premios(rifa_id);
