CREATE TABLE ia_processamentos (
    sguid UUID PRIMARY KEY,
    receita_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    tentativas INTEGER NOT NULL DEFAULT 0,
    resultado_json TEXT,
    erro_processamento TEXT,
    criado_em TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ia_processamentos_receita
        FOREIGN KEY (receita_id)
        REFERENCES receitas (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_ia_processamentos_status
        CHECK (status IN ('PENDENTE', 'PROCESSANDO', 'CONCLUIDO', 'ERRO')),
    CONSTRAINT ck_ia_processamentos_tentativas
        CHECK (tentativas >= 0)
);

CREATE INDEX idx_ia_processamentos_receita_criado
    ON ia_processamentos (receita_id, criado_em DESC);

CREATE INDEX idx_ia_processamentos_status
    ON ia_processamentos (status);
