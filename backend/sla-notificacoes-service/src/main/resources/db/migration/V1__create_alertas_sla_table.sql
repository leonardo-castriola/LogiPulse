CREATE TABLE IF NOT EXISTS alertas_sla (
    id UUID PRIMARY KEY,
    event_id UUID UNIQUE,
    remessa_id UUID NOT NULL,
    codigo_rastreio VARCHAR(20) NOT NULL,
    status_remessa VARCHAR(30) NOT NULL,
    status_sla VARCHAR(20) NOT NULL,
    mensagem VARCHAR(300) NOT NULL,
    prazo_limite TIMESTAMP WITH TIME ZONE NOT NULL,
    avaliado_em TIMESTAMP WITH TIME ZONE NOT NULL
);
