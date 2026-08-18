CREATE TABLE IF NOT EXISTS scan_records (
    id                BIGSERIAL PRIMARY KEY,
    device_id         TEXT,
    cdb               TEXT NOT NULL,
    os                TEXT,
    ean               TEXT NOT NULL,
    quantidade_caixas INTEGER NOT NULL DEFAULT 1,
    coletado_em       TIMESTAMP NOT NULL,
    recebido_em       TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (device_id, cdb, os, ean, coletado_em)
);

CREATE INDEX IF NOT EXISTS idx_scan_records_coletado_em ON scan_records (coletado_em);
