# SysProtect Receitas Médicas — Contratos da API (Frontend)

Fonte de verdade: controllers, DTOs, enums e `GlobalExceptionHandler` do backend
(`backend/src/main/java/com/sysprotect/receitasmedicas`). OpenAPI/Swagger disponível em
`/v3/api-docs`, mas os controllers foram conferidos diretamente.

## Configuração de conexão

| Item | Valor |
|------|-------|
| Base URL | `http://localhost:8080` |
| Prefixo API | `/api/v1` |
| Exemplo de endpoint | `http://localhost:8080/api/v1/receitas` |
| Porta frontend | `4200` (permitida pelo CORS do backend) |
| CORS | origens `localhost:3000`, `localhost:4200`, `127.0.0.1:4200`; `Allow-Credentials: true` |
| Autenticação | JWT Bearer em `Authorization` (não HttpOnly cookie) |
| Access token expiração | 15 min (900.000 ms) |
| Refresh token expiração | 30 dias (não há endpoint de refresh exposto) |
| IDs | UUID |
| Datas | ISO-8601 (`LocalDateTime`, `LocalDate`), fuso `America/Sao_Paulo` |
| Números decimais | `BigDecimal` (dosagem, etc.) |
| Paginação | Spring `Page<>` + `Pageable` (page, size, sort). Default size 20. **Índice 0-based** (padrão Spring: page=0 é a primeira página). |
| Erros | `ErroResponseDto { status, erro, mensagem, dataHora }` |

## Formato de erro (todos os endpoints)

Requisição com falha retorna `ErroResponseDto`:

```json
{
  "status": 400,
  "erro": "Erro de validação",
  "mensagem": "O código da receita é obrigatório",
  "dataHora": "2024-01-15T10:30:00Z"
}
```

Possíveis status: 400 (validação/regra de negócio), 401 (não autorizado), 403 (proibido),
404 (não encontrado), 409 (conflito de integridade), 500 (erro inesperado).

## Inventário de endpoints

### 1. Receitas — IMPLEMENTADO

`/api/v1/receitas`

| # | Método | URL | Parâmetros / Query | DTO entrada | DTO resposta | HTTP esperado | Permissão |
|---|--------|-----|-------------------|-------------|--------------|---------------|-----------|
| 1 | GET | `/receitas` | `page`, `size`, `sort`, `codigoReceita`, `situacaoAnalise`, `pacienteId`, `medicoId`, `unidadeGestoraId` | — | `Page<ReceitaResponseDto>` | 200 | autenticado |
| 2 | GET | `/receitas/{id}` | `id` (path, UUID) | — | `ReceitaResponseDto` | 200 | autenticado |
| 3 | POST | `/receitas` | — | `ReceitaRequestDto` | `ReceitaResponseDto` | 201 | autenticado |
| 4 | PATCH | `/receitas/{id}/situacao` | `id` (path) | `AtualizarSituacaoReceitaRequestDto` | `ReceitaResponseDto` | 200 | autenticado |
| 5 | DELETE | `/receitas/{id}` | `id` (path) | — | — | 204 | autenticado |

Exemplo de resposta (GET `/receitas/{id}`):

```json
{
  "id": "11111111-1111-1111-1111-111111111111",
  "codigoReceita": "REC-2024-0001",
  "hashConteudo": "a3f5...",
  "dataEmissao": "2024-01-15T10:00:00",
  "dataValidade": "2024-12-31",
  "assinaturaValida": true,
  "validadeOk": true,
  "situacaoAnalise": "NORMAL",
  "descricaoSituacao": "Normal",
  "paciente": { "id": "...", "nome": "Maria Silva", "cpf": "12345678901", "dataNascimento": "1980-05-20", "ativo": true },
  "medico": { "id": "...", "nome": "Dr. João", "crm": "12345", "ufCrm": "SP", "especialidade": "Cardiologia", "crmAtivo": true },
  "itens": [ { "id": "...", "medicamentoId": "...", "medicamentoNome": "Dipirona", "dosagemPrescrita": "500", "quantidade": 1, "posologia": "1x ao dia" } ],
  "fraudes": []
}
```

### 2. Fraudes — IMPLEMENTADO

`/api/v1/fraudes`

| # | Método | URL | Parâmetros / Query | DTO entrada | DTO resposta | HTTP esperado | Permissão |
|---|--------|-----|-------------------|-------------|--------------|---------------|-----------|
| 1 | GET | `/fraudes` | `page`, `size`, `sort`, `receitaId`, `tipoFraude`, `resolvida` | — | `Page<FraudeResponseDto>` | 200 | autenticado |
| 2 | GET | `/fraudes/{id}` | `id` (path, UUID) | — | `FraudeResponseDto` | 200 | autenticado |
| 3 | GET | `/fraudes/receita/{receitaId}` | `receitaId` (path) | — | `List<FraudeResponseDto>` | 200 | autenticado |
| 4 | PATCH | `/fraudes/{id}/resolucao` | `id` (path), `resolvida` (query, boolean) | — | `FraudeResponseDto` | 200 | autenticado |

### 3. Cenários de Teste — IMPLEMENTADO (escrita ADMIN)

`/api/v1/cenarios-teste`

| # | Método | URL | Permissão |
|---|--------|-----|-----------|
| 1 | GET | `/cenarios-teste` (paginado, filtros: `condicaoTesteId`, `nome`, `fraudeEsperada`) | autenticado |
| 2 | GET | `/cenarios-teste/{id}` | autenticado |
| 3 | POST | `/cenarios-teste` | `hasRole('ADMIN')` |
| 4 | PUT | `/cenarios-teste/{id}` | `hasRole('ADMIN')` |
| 5 | DELETE | `/cenarios-teste/{id}` | `hasRole('ADMIN')` |

### 4. Condições de Teste — IMPLEMENTADO (escrita ADMIN)

`/api/v1/condicoes-teste`

| # | Método | URL | Permissão |
|---|--------|-----|-----------|
| 1 | GET | `/condicoes-teste` (paginado, filtros: `tipoFraudeId`, `campoAlvo`, `ativa`) | autenticado |
| 2 | GET | `/condicoes-teste/{id}` | autenticado |
| 3 | POST | `/condicoes-teste` | `hasRole('ADMIN')` |
| 4 | PUT | `/condicoes-teste/{id}` | `hasRole('ADMIN')` |
| 5 | DELETE | `/condicoes-teste/{id}` | `hasRole('ADMIN')` |

### 5. Talões Ativos — IMPLEMENTADO

`/api/v1/taloes-ativos`: GET list (paginado), GET por id, POST, PUT, DELETE. Autenticado.

### 6. Talões Suspensos — IMPLEMENTADO

`/api/v1/taloes-suspensos`: GET list (paginado), GET por id, POST, PUT, DELETE. Autenticado.

### 7. Processamento IA — IMPLEMENTADO

`POST /api/v1/ia/processar` — corpo `IaProcessamentoRequestDto`, retorna `202 Accepted` com UUID. Autenticado.

### Enums relevantes (backend)

`SituacaoAnalise`: NORMAL(1), SUSPEITA(2), FRAUDE_A_CONFIRMAR(3), FRAUDE_CONFIRMADA(4), FALSO_POSITIVO(5).

`CategoriaFraude`: MEDICO_INVALIDO(1), CRM_INEXISTENTE(2), RECEITA_ADULTERADA(3),
RECEITA_DUPLICADA(4), PACIENTE_INEXISTENTE(5), MEDICAMENTO_INVALIDO(6), DOSAGEM_INVALIDA(7),
RECEITA_VENCIDA(8), ASSINATURA_INVALIDA(9), RECEITA_FALSA(10), TALAO_SUSPENSO(11).

## Endpoints NÃO implementados no backend (lacunas)

O SecurityConfig permite essas rotas, mas **não existem controllers HTTP**:

| Domínio | Endpoint esperado | Status | Observação |
|---------|------------------|--------|------------|
| Autenticação | `POST /api/v1/auth/login` | ✅ Implementado | `AuthController` existe no backend (`backend/src/main/java/com/sysprotect/receitasmedicas/controller/AuthController.java`). O frontend consome este endpoint via `AuthService.login`. |
| Pacientes | `/api/v1/pacientes` | ❌ Ausente | Service + repositório existem, sem controller. |
| Médicos | `/api/v1/medicos` | ❌ Ausente | Service + repositório existem, sem controller. |
| Medicamentos | `/api/v1/medicamentos` | ❌ Ausente | Service + repositório existem, sem controller. |
| Usuários | `/api/v1/usuarios` | ❌ Ausente | Service + repositório de `AppUser` existem, sem controller. |
| Tipo fraude | `/api/v1/tipo-fraudes` | ❌ Ausente | Service + repositório existem, sem controller. |
| Unidades gestoras | `/api/v1/unidades-gestoras` | ❌ Ausente | Service + repositório existem, sem controller. |
| Auditoria | — | ❌ Ausente | Não há service nem controller. |
| Refresh token | `POST /auth/refresh` | ❌ Ausente | Refresh token é gerado, mas não há endpoint. |
| Logout | `POST /auth/logout` | ❌ Ausente | Limpeza feita apenas no cliente (memória). |

Recomendação: essas lacunas devem ser comunicadas à equipe de backend. O frontend não finge integração — as páginas correspondentes exibem avisos de "sem endpoint backend".

## DTOs de request usados pelo frontend (tipados)

- `ReceitaRequest`: codigoReceita, hashConteudo, dataEmissao, dataValidade, assinaturaDigital?, pacienteId, medicoId, unidadeGestoraId, itens[].
- `ReceitaItemRequest`: medicamentoId, dosagemPrescrita, quantidade, posologia?.
- `AtualizarSituacaoReceitaRequest`: situacaoAnalise.
- `LoginRequest`: username, password.

## DTOs de response usados pelo frontend (tipados)

- `ReceitaResponse`, `PacienteResponse`, `MedicoResponse`, `ReceitaItemResponse`, `FraudeResponse`.
- `Page<T>` (estrutura Spring), `ApiError`, `AuthUser`.

## Regras de negócio observadas no backend

- Código e hash da receita devem ser únicos (409 caso duplicado).
- Criação de receita valida existência de paciente, médico, unidade gestora e medicamentos dos itens (404 se não encontrados).
- Situação inicial da receita: `NORMAL`. Validade OK comparada com data atual.
- Criação dispara evento de processamento assíncrono via RabbitMQ (IA).
- Alteração de situação de receita é livre (qualquer autenticado).
- Cenários/condições de teste: escrita restrita a `ADMIN`.
