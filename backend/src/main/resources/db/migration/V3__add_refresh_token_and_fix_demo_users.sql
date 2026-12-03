-- V3: Tabela de refresh tokens (persistência para rotação e revogação)
CREATE TABLE refresh_token (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    token VARCHAR(1024) NOT NULL UNIQUE,
    expiry_date TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
);

CREATE INDEX idx_refresh_token_token ON refresh_token (token);
CREATE INDEX idx_refresh_token_user_id ON refresh_token (user_id);

-- Correção das senhas dos usuários de demonstração para um valor conhecido (BCrypt de "123456").
-- Isso permite executar os testes de autenticação contra o banco real.
UPDATE app_user SET password = '$2b$10$m.oVnjhrJ9jy3qSsT3wDwOMIjIYEW9YHoI.dup7CdwRJPz9FX1Mwy' WHERE username = 'admin';
UPDATE app_user SET password = '$2b$10$m.oVnjhrJ9jy3qSsT3wDwOMIjIYEW9YHoI.dup7CdwRJPz9FX1Mwy' WHERE username = 'user';
