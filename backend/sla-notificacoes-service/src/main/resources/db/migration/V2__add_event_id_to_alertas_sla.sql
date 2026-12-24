ALTER TABLE alertas_sla
    ADD COLUMN IF NOT EXISTS event_id UUID;

CREATE UNIQUE INDEX IF NOT EXISTS uk_alertas_sla_event_id
    ON alertas_sla (event_id);
