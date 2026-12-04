# Análise de receitas com RabbitMQ e Gemini

## Fluxo

1. Depois que a receita é confirmada no banco, uma receita sem imagem cria um processamento `PENDENTE` com `sguid` e publica `IaProcessamentoRequestDto` na fila `sysprotect.ia.processamento`.
2. Para receitas com imagem, a API publica primeiro somente o evento OCR na fila `sysprotect.ocr.processamento`. O worker lê a imagem do MinIO, persiste o texto OCR e só então cria e publica o processamento de IA.
3. Com `GOOGLE_GENAI_ENABLED=true`, o worker de IA busca a imagem original no MinIO e envia ao Gemini a imagem, o OCR e os dados estruturados minimizados (sem CPF, data de nascimento, nome do paciente, nome da unidade, hash ou assinatura digital). A resposta `IaResultadoResponseDto` é publicada em `sysprotect.ia.resposta`.
4. O listener de resposta correlaciona o mesmo `sguid`, valida a receita, persiste o JSON em `ia_processamentos.resultado_json` e `receita_processamentos.resultado_gemini`, e conclui o processamento da imagem. Uma decisão já tomada pelo operador não é sobrescrita.
5. Falhas de consumo são repetidas até três vezes. Após o limite, o processamento fica com status `ERRO` e a mensagem é rejeitada; o erro pode ser consultado pela API.

## Topologia

```text
sysprotect.ia.exchange (direct)
├── ia.processamento ──> sysprotect.ia.processamento ──> listener Gemini
├── ia.resposta ───────> sysprotect.ia.resposta ───────> listener persistência
└── ocr.processamento ─> sysprotect.ocr.processamento ─> OCR ─> publicação IA
```

O `sguid` é incluído no corpo da mensagem e nos metadados `messageId` e `correlationId`.

## Configuração

Configure no ambiente da API:

```dotenv
GOOGLE_GENAI_ENABLED=true
GOOGLE_GENAI_API_KEY=seu-token
GOOGLE_GENAI_MODEL=gemini-4-hydrogen
SPRING_RABBITMQ_HOST=localhost
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=sysprotect
SPRING_RABBITMQ_PASSWORD=sysprotect
```

`GOOGLE_API_KEY` também é aceito como alternativa para a chave. Quando o Gemini está desabilitado, o consumidor de processamento não é iniciado; o consumidor de respostas permanece ativo para respostas de um serviço externo.

## API e situação

- `POST /api/v1/ia/processar`: publica uma solicitação e responde `202 Accepted` com o `sguid`.
- `GET /api/v1/ia/{sguid}`: retorna status, tentativas, erro e resultado. O usuário precisa ter acesso à unidade gestora da receita.
- `GET /api/v1/ia/receitas/{receitaId}`: retorna o processamento mais recente para a tela administrativa de análise.
- Status de execução: `PENDENTE`, `PROCESSANDO`, `CONCLUIDO` ou `ERRO`.
- Sem evidências, a receita permanece `NORMAL`; evidências com confiança abaixo de `0.80` ficam como `SUSPEITA`; a partir de `0.80`, ficam como `FRAUDE_A_CONFIRMAR`. A IA não confirma fraude nem substitui a decisão do operador.
- Como a imagem médica pode conter dados pessoais, habilite a integração com Gemini somente após revisar os requisitos de privacidade e tratamento de dados do provedor.
