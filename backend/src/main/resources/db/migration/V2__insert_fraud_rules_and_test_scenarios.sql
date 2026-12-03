INSERT INTO role (role_name, enabled)
VALUES
    ('ROLE_USER', TRUE),
    ('ROLE_ADMIN', TRUE)
ON CONFLICT (role_name) DO NOTHING;

INSERT INTO app_user (username, password, full_name, enabled)
VALUES
    (
        'admin',
        '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK',
        'Administrator',
        TRUE
    ),
    (
        'user',
        '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK',
        'System User',
        TRUE
    )
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_user u
CROSS JOIN role r
WHERE
    (u.username = 'admin' AND r.role_name IN ('ROLE_ADMIN', 'ROLE_USER'))
    OR
    (u.username = 'user' AND r.role_name = 'ROLE_USER')
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO unidade_gestora (codigo, nome, descricao, ativo)
VALUES
    (
        'UG-001',
        'Unidade Gestora Sobral',
        'Unidade responsavel pelo controle de receitas do municipio de Sobral',
        TRUE
    ),
    (
        'UG-002',
        'Unidade Gestora Sao Paulo',
        'Unidade responsavel pelo controle de receitas do estado de Sao Paulo',
        TRUE
    ),
    (
        'UG-003',
        'Unidade Gestora Blumenau',
        'Unidade responsavel pelo controle de receitas do municipio de Blumenau',
        TRUE
    ),
    (
        'UG-004',
        'Unidade Gestora Curitiba',
        'Unidade responsavel pelo controle de receitas do municipio de Curitiba',
        TRUE
    )
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO user_unidade_gestora (user_id, unidade_gestora_id)
SELECT u.id, ug.id
FROM app_user u
CROSS JOIN unidade_gestora ug
WHERE u.username = 'admin'
ON CONFLICT (user_id, unidade_gestora_id) DO NOTHING;

INSERT INTO user_unidade_gestora (user_id, unidade_gestora_id)
SELECT u.id, ug.id
FROM app_user u
JOIN unidade_gestora ug
    ON ug.codigo IN ('UG-001', 'UG-003')
WHERE u.username = 'user'
ON CONFLICT (user_id, unidade_gestora_id) DO NOTHING;

INSERT INTO pacientes (nome, cpf, data_nascimento, ativo)
VALUES
    ('Joao Carlos Pereira',       '90000000001', '1988-04-12', TRUE),
    ('Maria Eduarda Santos',      '90000000002', '1992-07-25', TRUE),
    ('Pedro Henrique Oliveira',   '90000000003', '1975-09-20', TRUE),
    ('Ana Beatriz Costa',         '90000000004', '2000-01-15', TRUE),
    ('Carlos Eduardo Ferreira',   '90000000005', '1968-11-03', TRUE),
    ('Juliana Martins Ribeiro',   '90000000006', '1985-06-18', TRUE),
    ('Lucas Gabriel Almeida',     '90000000007', '1998-03-22', TRUE),
    ('Fernanda Lima Rodrigues',   '90000000008', '1979-12-09', TRUE),
    ('Rafael Augusto Carvalho',   '90000000009', '1990-08-14', TRUE),
    ('Camila Souza Mendes',       '90000000010', '2002-05-30', TRUE),
    ('Roberto Mendes Silva',      '90000000011', '1959-02-17', TRUE),
    ('Patricia Gomes Nascimento', '90000000012', '1983-10-11', TRUE),
    ('Bruno Cesar Moreira',       '90000000013', '1995-04-08', FALSE),
    ('Larissa Fernandes Lima',    '90000000014', '1972-07-19', TRUE),
    ('Marcelo Antonio Barbosa',   '90000000015', '1965-12-27', TRUE)
ON CONFLICT (cpf) DO NOTHING;

INSERT INTO medicos (nome, crm, uf_crm, especialidade, crm_ativo)
VALUES
    ('Dr. Alexandre Martins',   '90001', 'SC', 'Clinica Medica', TRUE),
    ('Dra. Mariana Costa',      '90002', 'SC', 'Psiquiatria', TRUE),
    ('Dr. Roberto Almeida',     '90003', 'SP', 'Cardiologia', TRUE),
    ('Dra. Fernanda Oliveira',  '90004', 'SP', 'Neurologia', TRUE),
    ('Dr. Ricardo Santos',      '90005', 'CE', 'Clinica Medica', TRUE),
    ('Dra. Juliana Ferreira',   '90006', 'CE', 'Pediatria', TRUE),
    ('Dr. Eduardo Ribeiro',     '90007', 'PR', 'Ortopedia', TRUE),
    ('Dra. Camila Mendes',      '90008', 'PR', 'Psiquiatria', FALSE),
    ('Dr. Paulo Henrique',      '90009', 'SC', 'Dermatologia', TRUE),
    ('Dra. Beatriz Carvalho',   '90010', 'SP', 'Ginecologia', TRUE)
ON CONFLICT (crm, uf_crm) DO NOTHING;

INSERT INTO medicamentos (
    nome,
    codigo_anvisa,
    principio_ativo,
    dosagem_maxima_diaria,
    unidade_medida,
    controlado,
    ativo
)
VALUES
    ('Ritalina 10 mg', 'TEST-ANVISA-001', 'Cloridrato de Metilfenidato', 60.00, 'mg', TRUE, TRUE),
    ('Diazepam 10 mg', 'TEST-ANVISA-002', 'Diazepam', 40.00, 'mg', TRUE, TRUE),
    ('Amoxicilina 500 mg', 'TEST-ANVISA-003', 'Amoxicilina', 3000.00, 'mg', FALSE, TRUE),
    ('Paracetamol 750 mg', 'TEST-ANVISA-004', 'Paracetamol', 3000.00, 'mg', FALSE, TRUE),
    ('Ibuprofeno 600 mg', 'TEST-ANVISA-005', 'Ibuprofeno', 2400.00, 'mg', FALSE, TRUE),
    ('Losartana 50 mg', 'TEST-ANVISA-006', 'Losartana Potassica', 100.00, 'mg', FALSE, TRUE),
    ('Sertralina 50 mg', 'TEST-ANVISA-007', 'Cloridrato de Sertralina', 200.00, 'mg', TRUE, TRUE),
    ('Clonazepam 2 mg', 'TEST-ANVISA-008', 'Clonazepam', 20.00, 'mg', TRUE, TRUE),
    ('Omeprazol 20 mg', 'TEST-ANVISA-009', 'Omeprazol', 80.00, 'mg', FALSE, TRUE),
    ('Metformina 850 mg', 'TEST-ANVISA-010', 'Cloridrato de Metformina', 2550.00, 'mg', FALSE, TRUE),
    ('Atenolol 50 mg', 'TEST-ANVISA-011', 'Atenolol', 100.00, 'mg', FALSE, TRUE),
    ('Fluoxetina 20 mg', 'TEST-ANVISA-012', 'Cloridrato de Fluoxetina', 80.00, 'mg', TRUE, TRUE),
    ('Prednisona 20 mg', 'TEST-ANVISA-013', 'Prednisona', 100.00, 'mg', FALSE, TRUE),
    ('Dipirona 500 mg', 'TEST-ANVISA-014', 'Dipirona Sodica', 4000.00, 'mg', FALSE, TRUE),
    ('Azitromicina 500 mg', 'TEST-ANVISA-015', 'Azitromicina', 500.00, 'mg', FALSE, TRUE),
    ('Medicamento inativo A', 'TEST-ANVISA-016', 'Substancia de Teste A', 50.00, 'mg', FALSE, FALSE),
    ('Medicamento inativo B', 'TEST-ANVISA-017', 'Substancia de Teste B', 100.00, 'mg', FALSE, FALSE),
    ('Alprazolam 1 mg', 'TEST-ANVISA-018', 'Alprazolam', 4.00, 'mg', TRUE, TRUE),
    ('Quetiapina 25 mg', 'TEST-ANVISA-019', 'Hemifumarato de Quetiapina', 800.00, 'mg', TRUE, TRUE),
    ('Cetirizina 10 mg', 'TEST-ANVISA-020', 'Dicloridrato de Cetirizina', 20.00, 'mg', FALSE, TRUE)
ON CONFLICT (codigo_anvisa) DO NOTHING;

INSERT INTO tipos_fraude (codigo, descricao, severidade)
VALUES
    ('MEDICO_INVALIDO', 'Registro do medico invalido ou inativo', 5),
    ('CRM_INEXISTENTE', 'CRM nao encontrado na base do conselho', 5),
    ('RECEITA_ADULTERADA', 'Conteudo da receita modificado apos emissao', 5),
    ('RECEITA_DUPLICADA', 'Mesma receita submetida mais de uma vez', 4),
    ('PACIENTE_INEXISTENTE', 'Paciente nao cadastrado ou invalido', 4),
    ('MEDICAMENTO_INVALIDO', 'Medicamento nao registrado ou inativo', 4),
    ('DOSAGEM_INVALIDA', 'Dosagem prescrita fora dos limites permitidos', 5),
    ('RECEITA_VENCIDA', 'Prazo de validade da receita expirado', 3),
    ('ASSINATURA_INVALIDA', 'Assinatura digital ou do emitente invalida', 5),
    ('RECEITA_FALSA', 'Autenticidade da notificacao de receita nao verificada', 5)
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO condicoes_teste (
    tipo_fraude_id,
    campo_alvo,
    operador,
    valor_esperado,
    ativa
)
SELECT
    tf.id,
    dados.campo,
    dados.operador,
    dados.valor,
    TRUE
FROM (
    VALUES
        ('MEDICO_INVALIDO', 'crm_ativo', 'EQUALS', 'false'),
        ('CRM_INEXISTENTE', 'crm', 'NOT_EXISTS', 'true'),
        ('RECEITA_ADULTERADA', 'hash_conteudo', 'NOT_MATCH', 'original'),
        ('RECEITA_DUPLICADA', 'hash_conteudo', 'EXISTS', 'true'),
        ('PACIENTE_INEXISTENTE', 'paciente_id', 'NOT_EXISTS', 'true'),
        ('MEDICAMENTO_INVALIDO', 'ativo', 'EQUALS', 'false'),
        ('DOSAGEM_INVALIDA', 'dosagem_prescrita', 'GREATER_THAN', 'dosagem_maxima_diaria'),
        ('RECEITA_VENCIDA', 'validade_ok', 'EQUALS', 'false'),
        ('ASSINATURA_INVALIDA', 'assinatura_valida', 'EQUALS', 'false'),
        ('RECEITA_FALSA', 'assinatura_digital', 'NOT_EXISTS', 'true')
) AS dados(codigo, campo, operador, valor)
JOIN tipos_fraude tf
    ON tf.codigo = dados.codigo
WHERE NOT EXISTS (
    SELECT 1
    FROM condicoes_teste ct
    WHERE ct.tipo_fraude_id = tf.id
      AND ct.campo_alvo = dados.campo
      AND ct.operador = dados.operador
);

INSERT INTO cenarios_teste (
    condicao_teste_id,
    nome,
    entrada_simulada,
    fraude_esperada
)
SELECT
    ct.id,
    dados.nome,
    dados.entrada,
    dados.fraude
FROM (
    VALUES
        ('MEDICO_INVALIDO', 'Medico ativo', 'crm_ativo = true', FALSE),
        ('MEDICO_INVALIDO', 'Medico inativo', 'crm_ativo = false', TRUE),
        ('CRM_INEXISTENTE', 'CRM cadastrado', 'crm existente', FALSE),
        ('CRM_INEXISTENTE', 'CRM inexistente', 'crm nao encontrado', TRUE),
        ('RECEITA_ADULTERADA', 'Hash original', 'hash original preservado', FALSE),
        ('RECEITA_ADULTERADA', 'Hash modificado', 'hash diferente do original', TRUE),
        ('RECEITA_DUPLICADA', 'Hash novo', 'hash inexistente', FALSE),
        ('RECEITA_DUPLICADA', 'Hash repetido', 'hash ja cadastrado', TRUE),
        ('PACIENTE_INEXISTENTE', 'Paciente cadastrado', 'paciente existente', FALSE),
        ('PACIENTE_INEXISTENTE', 'Paciente inexistente', 'paciente nao encontrado', TRUE),
        ('MEDICAMENTO_INVALIDO', 'Medicamento ativo', 'ativo = true', FALSE),
        ('MEDICAMENTO_INVALIDO', 'Medicamento inativo', 'ativo = false', TRUE),
        ('DOSAGEM_INVALIDA', 'Dosagem permitida', 'dosagem dentro do limite', FALSE),
        ('DOSAGEM_INVALIDA', 'Dosagem excedida', 'dosagem acima do limite', TRUE),
        ('RECEITA_VENCIDA', 'Receita valida', 'validade_ok = true', FALSE),
        ('RECEITA_VENCIDA', 'Receita vencida', 'validade_ok = false', TRUE),
        ('ASSINATURA_INVALIDA', 'Assinatura valida', 'assinatura_valida = true', FALSE),
        ('ASSINATURA_INVALIDA', 'Assinatura invalida', 'assinatura_valida = false', TRUE),
        ('RECEITA_FALSA', 'Assinatura presente', 'assinatura digital informada', FALSE),
        ('RECEITA_FALSA', 'Assinatura ausente', 'assinatura digital ausente', TRUE)
) AS dados(codigo, nome, entrada, fraude)
JOIN tipos_fraude tf
    ON tf.codigo = dados.codigo
JOIN condicoes_teste ct
    ON ct.tipo_fraude_id = tf.id
   AND ct.ativa = TRUE
WHERE NOT EXISTS (
    SELECT 1
    FROM cenarios_teste c
    WHERE c.condicao_teste_id = ct.id
      AND c.nome = dados.nome
);

INSERT INTO talao_ativo (
    unidade_gestora_id,
    serie,
    numeracao_inicial,
    numeracao_final,
    observacao,
    usuario_cadastro_id,
    data_criacao
)
SELECT
    ug.id,
    dados.serie,
    dados.inicial,
    dados.final,
    dados.observacao,
    u.id,
    CURRENT_TIMESTAMP
FROM (
    VALUES
        ('UG-001', 'A', 31850001, 31851000, 'Talao ativo de teste - Sobral'),
        ('UG-002', 'B', 95145001, 95146000, 'Talao ativo de teste - Sao Paulo'),
        ('UG-003', 'C', 72000001, 72001000, 'Talao ativo de teste - Blumenau'),
        ('UG-004', 'D', 83000001, 83001000, 'Talao ativo de teste - Curitiba')
) AS dados(codigo_ug, serie, inicial, final, observacao)
JOIN unidade_gestora ug
    ON ug.codigo = dados.codigo_ug
JOIN app_user u
    ON u.username = 'admin'
WHERE NOT EXISTS (
    SELECT 1
    FROM talao_ativo ta
    WHERE ta.unidade_gestora_id = ug.id
      AND ta.serie = dados.serie
      AND ta.numeracao_inicial = dados.inicial
      AND ta.numeracao_final = dados.final
);

INSERT INTO talao_suspenso (
    unidade_gestora_id,
    serie,
    numeracao_inicial,
    numeracao_final,
    observacao,
    usuario_cadastro_id,
    data_criacao
)
SELECT
    ug.id,
    dados.serie,
    dados.inicial,
    dados.final,
    dados.observacao,
    u.id,
    CURRENT_TIMESTAMP
FROM (
    VALUES
        ('UG-001', 'A', 31851001, 31852000, 'Suspenso para investigacao'),
        ('UG-002', 'B', 95146001, 95147000, 'Suspenso por divergencia de numeracao'),
        ('UG-003', 'C', 72001001, 72002000, 'Suspenso preventivamente')
) AS dados(codigo_ug, serie, inicial, final, observacao)
JOIN unidade_gestora ug
    ON ug.codigo = dados.codigo_ug
JOIN app_user u
    ON u.username = 'admin'
WHERE NOT EXISTS (
    SELECT 1
    FROM talao_suspenso ts
    WHERE ts.unidade_gestora_id = ug.id
      AND ts.serie = dados.serie
      AND ts.numeracao_inicial = dados.inicial
      AND ts.numeracao_final = dados.final
);

INSERT INTO receitas (
    codigo_receita,
    hash_conteudo,
    data_emissao,
    data_validade,
    assinatura_digital,
    assinatura_valida,
    validade_ok,
    situacao_analise,
    paciente_id,
    medico_id,
    unidade_gestora_id
)
SELECT
    d.codigo,
    md5('SYSPROTECT-' || d.codigo),
    d.emissao::TIMESTAMP,
    d.validade::DATE,
    d.assinatura,
    d.assinatura_valida,
    d.validade_ok,
    d.situacao,
    p.id,
    m.id,
    ug.id
FROM (
    VALUES
        ('SC-000001-A', '90000000001', '90001', 'SC', 'UG-003', '2026-11-20 09:00:00', '2026-12-20', 'ASSINATURA-001', TRUE, TRUE, 1),
        ('SC-000002-A', '90000000002', '90002', 'SC', 'UG-003', '2026-11-21 10:00:00', '2026-12-21', 'ASSINATURA-002', TRUE, TRUE, 2),
        ('SP-000003-B', '90000000003', '90003', 'SP', 'UG-002', '2026-11-22 11:00:00', '2026-12-22', 'ASSINATURA-003', TRUE, TRUE, 1),
        ('SP-000004-B', '90000000004', '90004', 'SP', 'UG-002', '2025-01-10 08:00:00', '2025-02-10', 'ASSINATURA-004', TRUE, FALSE, 3),
        ('CE-000005-A', '90000000005', '90005', 'CE', 'UG-001', '2026-11-23 14:00:00', '2026-12-23', 'ASSINATURA-005', FALSE, TRUE, 3),
        ('CE-000006-A', '90000000006', '90006', 'CE', 'UG-001', '2026-11-24 15:00:00', '2026-12-24', 'ASSINATURA-006', TRUE, TRUE, 1),
        ('PR-000007-C', '90000000007', '90007', 'PR', 'UG-004', '2026-11-25 09:30:00', '2026-12-25', 'ASSINATURA-007', TRUE, TRUE, 2),
        ('PR-000008-C', '90000000008', '90008', 'PR', 'UG-004', '2026-11-26 10:30:00', '2026-12-26', 'ASSINATURA-008', TRUE, TRUE, 3),
        ('SC-000009-A', '90000000009', '90009', 'SC', 'UG-003', '2026-11-27 13:00:00', '2026-12-27', 'ASSINATURA-009', TRUE, TRUE, 1),
        ('SP-000010-B', '90000000010', '90010', 'SP', 'UG-002', '2026-11-28 16:00:00', '2026-12-28', 'ASSINATURA-010', TRUE, TRUE, 4),
        ('CE-000011-A', '90000000011', '90005', 'CE', 'UG-001', '2026-11-29 08:00:00', '2026-12-29', 'ASSINATURA-011', TRUE, TRUE, 1),
        ('CE-000012-A', '90000000012', '90006', 'CE', 'UG-001', '2026-11-30 09:00:00', '2026-12-30', 'ASSINATURA-012', TRUE, TRUE, 2),
        ('SC-000013-A', '90000000013', '90001', 'SC', 'UG-003', '2026-12-01 10:00:00', '2026-12-31', 'ASSINATURA-013', TRUE, TRUE, 1),
        ('SP-000014-B', '90000000014', '90003', 'SP', 'UG-002', '2026-12-01 11:00:00', '2026-12-31', 'ASSINATURA-014', TRUE, TRUE, 5),
        ('PR-000015-C', '90000000015', '90007', 'PR', 'UG-004', '2026-12-02 12:00:00', '2027-01-01', 'ASSINATURA-015', TRUE, TRUE, 1)
) AS d(
    codigo, cpf, crm, uf, unidade, emissao, validade,
    assinatura, assinatura_valida, validade_ok, situacao
)
JOIN pacientes p
    ON p.cpf = d.cpf
JOIN medicos m
    ON m.crm = d.crm
   AND m.uf_crm = d.uf
JOIN unidade_gestora ug
    ON ug.codigo = d.unidade
ON CONFLICT (codigo_receita) DO NOTHING;

INSERT INTO receita_itens (
    receita_id,
    medicamento_id,
    dosagem_prescrita,
    quantidade,
    posologia
)
SELECT
    r.id,
    m.id,
    d.dosagem,
    d.quantidade,
    d.posologia
FROM (
    VALUES
        ('SC-000001-A', 'TEST-ANVISA-001', 10.00, 30, '1 comprimido pela manha'),
        ('SC-000002-A', 'TEST-ANVISA-007', 50.00, 30, '1 comprimido ao dia'),
        ('SP-000003-B', 'TEST-ANVISA-006', 50.00, 30, '1 comprimido pela manha'),
        ('SP-000004-B', 'TEST-ANVISA-004', 750.00, 20, '1 comprimido a cada 8 horas'),
        ('CE-000005-A', 'TEST-ANVISA-002', 10.00, 20, '1 comprimido a noite'),
        ('CE-000006-A', 'TEST-ANVISA-003', 500.00, 21, '1 capsula a cada 8 horas'),
        ('PR-000007-C', 'TEST-ANVISA-008', 2.00, 30, '1 comprimido a noite'),
        ('PR-000008-C', 'TEST-ANVISA-009', 20.00, 30, '1 capsula em jejum'),
        ('SC-000009-A', 'TEST-ANVISA-014', 500.00, 20, '1 comprimido se necessario'),
        ('SP-000010-B', 'TEST-ANVISA-010', 850.00, 60, '1 comprimido apos refeicoes'),
        ('CE-000011-A', 'TEST-ANVISA-015', 500.00, 3, '1 comprimido ao dia'),
        ('CE-000012-A', 'TEST-ANVISA-013', 20.00, 10, '1 comprimido pela manha'),
        ('SC-000013-A', 'TEST-ANVISA-016', 50.00, 30, 'Medicamento inativo para teste'),
        ('SP-000014-B', 'TEST-ANVISA-005', 600.00, 30, '1 comprimido a cada 8 horas'),
        ('PR-000015-C', 'TEST-ANVISA-018', 1.00, 30, '1 comprimido conforme prescricao')
) AS d(codigo_receita, codigo_medicamento, dosagem, quantidade, posologia)
JOIN receitas r
    ON r.codigo_receita = d.codigo_receita
JOIN medicamentos m
    ON m.codigo_anvisa = d.codigo_medicamento
WHERE NOT EXISTS (
    SELECT 1
    FROM receita_itens ri
    WHERE ri.receita_id = r.id
      AND ri.medicamento_id = m.id
);

INSERT INTO fraudes (
    receita_id,
    tipo_fraude_id,
    data_deteccao,
    detalhes_evidencia,
    resolvida
)
SELECT
    r.id,
    tf.id,
    d.data_deteccao::TIMESTAMP,
    d.evidencia,
    d.resolvida
FROM (
    VALUES
        ('SP-000004-B', 'RECEITA_VENCIDA', '2026-12-01 10:00:00', 'Receita com prazo de validade expirado.', FALSE),
        ('CE-000005-A', 'ASSINATURA_INVALIDA', '2026-12-01 11:00:00', 'Assinatura digital nao validada.', FALSE),
        ('PR-000008-C', 'MEDICO_INVALIDO', '2026-12-01 12:00:00', 'Medico com CRM inativo.', FALSE),
        ('SC-000013-A', 'MEDICAMENTO_INVALIDO', '2026-12-02 09:00:00', 'Medicamento vinculado encontra-se inativo.', FALSE),
        ('SP-000014-B', 'DOSAGEM_INVALIDA', '2026-12-02 10:00:00', 'Dosagem prescrita acima do limite diario cadastrado.', FALSE),
        ('CE-000006-A', 'RECEITA_ADULTERADA', '2026-12-02 11:00:00', 'Divergencia entre o hash calculado e o conteudo recebido.', TRUE),
        ('SP-000010-B', 'RECEITA_DUPLICADA', '2026-12-02 13:00:00', 'Tentativa de reapresentacao de receita.', FALSE),
        ('CE-000011-A', 'RECEITA_FALSA', '2026-12-02 14:00:00', 'Autenticidade da notificacao nao confirmada.', FALSE)
) AS d(codigo_receita, codigo_fraude, data_deteccao, evidencia, resolvida)
JOIN receitas r
    ON r.codigo_receita = d.codigo_receita
JOIN tipos_fraude tf
    ON tf.codigo = d.codigo_fraude
WHERE NOT EXISTS (
    SELECT 1
    FROM fraudes f
    WHERE f.receita_id = r.id
      AND f.tipo_fraude_id = tf.id
);

INSERT INTO receita_processamentos (
    receita_id,
    imagem_object_key,
    imagem_nome_original,
    imagem_content_type,
    status,
    texto_ocr,
    resultado_gemini,
    tentativas,
    erro_processamento,
    criado_em,
    atualizado_em
)
SELECT
    r.id,
    d.object_key,
    d.nome_original,
    'image/jpeg',
    d.status,
    d.ocr,
    d.gemini,
    d.tentativas,
    d.erro,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM (
    VALUES
        ('SC-000001-A', 'receitas/sc-000001-a.jpg', 'receita-sc-001.jpg', 'CONCLUIDO', 'Paciente Joao Carlos. Medicamento Ritalina 10mg.', 'Receita processada. Dados identificados.', 1, NULL),
        ('SC-000002-A', 'receitas/sc-000002-a.jpg', 'receita-sc-002.jpg', 'CONCLUIDO', 'Paciente Maria Eduarda. Medicamento Sertralina 50mg.', 'Receita processada com sucesso.', 1, NULL),
        ('SP-000003-B', 'receitas/sp-000003-b.jpg', 'receita-sp-003.jpg', 'CONCLUIDO', 'Paciente Pedro Henrique. Losartana 50mg.', 'Receita aparentemente valida.', 1, NULL),
        ('SP-000004-B', 'receitas/sp-000004-b.jpg', 'receita-sp-004.jpg', 'CONCLUIDO', 'Receita com data antiga.', 'Identificado prazo de validade expirado.', 1, NULL),
        ('CE-000005-A', 'receitas/ce-000005-a.jpg', 'receita-ce-005.jpg', 'ERRO', 'Texto OCR parcialmente identificado.', NULL, 3, 'Falha ao validar assinatura.'),
        ('CE-000006-A', 'receitas/ce-000006-a.jpg', 'receita-ce-006.jpg', 'CONCLUIDO', 'Paciente Juliana Ribeiro. Amoxicilina 500mg.', 'Divergencia identificada na verificacao de integridade.', 2, NULL),
        ('PR-000007-C', 'receitas/pr-000007-c.jpg', 'receita-pr-007.jpg', 'OCR_EM_ANDAMENTO', NULL, NULL, 1, NULL),
        ('PR-000008-C', 'receitas/pr-000008-c.jpg', 'receita-pr-008.jpg', 'CONCLUIDO', 'Receita de clonazepam.', 'CRM do medico inativo.', 1, NULL),
        ('SC-000009-A', 'receitas/sc-000009-a.jpg', 'receita-sc-009.jpg', 'PENDENTE', NULL, NULL, 0, NULL),
        ('SP-000010-B', 'receitas/sp-000010-b.jpg', 'receita-sp-010.jpg', 'IA_EM_ANDAMENTO', 'Metformina 850mg. Quantidade 60.', NULL, 1, NULL),
        ('CE-000011-A', 'receitas/ce-000011-a.jpg', 'receita-ce-011.jpg', 'CONCLUIDO', 'Azitromicina 500mg.', 'Analise concluida.', 1, NULL),
        ('CE-000012-A', 'receitas/ce-000012-a.jpg', 'receita-ce-012.jpg', 'ERRO', NULL, NULL, 3, 'Falha simulada na comunicacao com OCR.')
) AS d(codigo_receita, object_key, nome_original, status, ocr, gemini, tentativas, erro)
JOIN receitas r
    ON r.codigo_receita = d.codigo_receita
WHERE NOT EXISTS (
    SELECT 1
    FROM receita_processamentos rp
    WHERE rp.receita_id = r.id
);

INSERT INTO audit_log (
    actor_username,
    http_method,
    request_path,
    response_status,
    created_at
)
SELECT
    d.usuario,
    d.metodo,
    d.caminho,
    d.status,
    d.data::TIMESTAMP WITH TIME ZONE
FROM (
    VALUES
        ('admin', 'POST', '/api/auth/login', 200, '2026-12-01 08:00:00-03'),
        ('admin', 'GET', '/api/unidades-gestoras', 200, '2026-12-01 08:05:00-03'),
        ('admin', 'GET', '/api/pacientes', 200, '2026-12-01 08:10:00-03'),
        ('admin', 'POST', '/api/pacientes', 201, '2026-12-01 08:15:00-03'),
        ('admin', 'GET', '/api/medicos', 200, '2026-12-01 08:20:00-03'),
        ('admin', 'GET', '/api/medicamentos', 200, '2026-12-01 08:25:00-03'),
        ('admin', 'GET', '/api/receitas', 200, '2026-12-01 08:30:00-03'),
        ('admin', 'POST', '/api/receitas', 201, '2026-12-01 08:35:00-03'),
        ('admin', 'GET', '/api/fraudes', 200, '2026-12-01 08:40:00-03'),
        ('admin', 'GET', '/api/taloes', 200, '2026-12-01 08:45:00-03'),
        ('user', 'POST', '/api/auth/login', 200, '2026-12-02 09:00:00-03'),
        ('user', 'GET', '/api/receitas', 200, '2026-12-02 09:05:00-03'),
        ('user', 'GET', '/api/pacientes', 200, '2026-12-02 09:10:00-03'),
        ('user', 'POST', '/api/receitas', 201, '2026-12-02 09:15:00-03'),
        ('user', 'GET', '/api/fraudes', 403, '2026-12-02 09:20:00-03'),
        ('user', 'GET', '/api/usuarios', 403, '2026-12-02 09:25:00-03'),
        ('admin', 'PUT', '/api/medicos/1', 200, '2026-12-02 10:00:00-03'),
        ('admin', 'GET', '/api/processamentos', 200, '2026-12-02 10:05:00-03'),
        ('admin', 'POST', '/api/processamentos/ocr', 202, '2026-12-02 10:10:00-03'),
        ('user', 'GET', '/api/unidades-gestoras', 200, '2026-12-02 10:15:00-03')
) AS d(usuario, metodo, caminho, status, data)
WHERE NOT EXISTS (
    SELECT 1
    FROM audit_log a
    WHERE a.actor_username = d.usuario
      AND a.http_method = d.metodo
      AND a.request_path = d.caminho
      AND a.response_status = d.status
      AND a.created_at = d.data::TIMESTAMP WITH TIME ZONE
);