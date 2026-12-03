CREATE TABLE receita_processamentos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receita_id UUID NOT NULL,
    imagem_object_key VARCHAR(512) NOT NULL,
    imagem_nome_original VARCHAR(255),
    imagem_content_type VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    texto_ocr TEXT,
    resultado_gemini TEXT,
    tentativas INTEGER NOT NULL DEFAULT 0,
    erro_processamento TEXT,
    criado_em TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_receita_processamentos_receita UNIQUE (receita_id),
    CONSTRAINT uk_receita_processamentos_imagem UNIQUE (imagem_object_key),
    CONSTRAINT fk_receita_processamentos_receita
        FOREIGN KEY (receita_id)
        REFERENCES receitas (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_receita_processamentos_status
        CHECK (status IN ('PENDENTE', 'OCR_EM_ANDAMENTO', 'IA_EM_ANDAMENTO', 'CONCLUIDO', 'ERRO')),
    CONSTRAINT ck_receita_processamentos_tentativas
        CHECK (tentativas >= 0)
);

CREATE INDEX idx_receita_processamentos_status
    ON receita_processamentos (status);
