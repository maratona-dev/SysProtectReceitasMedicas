INSERT INTO tipos_fraude (
    codigo,
    descricao,
    severidade
)
VALUES (
    'TALAO_SUSPENSO',
    'Numeração pertencente a talão suspenso ou não autorizado',
    5
)
ON CONFLICT (codigo) DO NOTHING;
