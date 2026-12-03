# Request/Reply assíncrono com RabbitMQ
```
APP 1 - SysProtect API
       │
       │ envia JSON + SGUID
       ▼
┌─────────────────────────┐
│       RabbitMQ          │
│                         │
│ fila: ia.processamento  │
└────────────┬────────────┘
             │
             ▼
APP 2 - Serviço IA
       │
       │ processa
       │
       │ responde JSON + mesmo SGUID
       ▼
┌─────────────────────────┐
│       RabbitMQ          │
│                         │
│ fila: ia.resposta      │
└────────────┬────────────┘
             │
             ▼
APP 1
```

# FLOW 
```
recebe mensagem
      ↓
processa IA
      ↓
gera resultado
      ↓
publica resposta
```

### Resposta da IA

```json
{
  "sguid": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PROCESSADO",
  "resultado": {
    "fraude": true,
    "confianca": 0.97,
    "categoria": "RECEITA_ADULTERADA"
  }
}
```

# processamento
```
APP 1
  │
  │ IaProcessamentoRequestDto
  │ sguid = UUID
  ▼
RabbitMQ
  │
  ▼
APP 2 - IA
  │
  │ processa receita
  │ verifica médico
  │ verifica paciente
  │ verifica medicamento
  │ verifica assinatura
  │ verifica validade
  │ verifica fraude
  ▼
RabbitMQ
  │
  │ IaResultadoResponseDto
  │ mesmo sguid
  ▼
APP 1
```

```
solicitação:
sguid = 550e8400-e29b-41d4-a716-446655440000

              ↓

resposta:
sguid = 550e8400-e29b-41d4-a716-446655440000
```

# Estrutura que teremos : 

```
RabbitMQ
│
└── sysprotect.ia.exchange
    │
    ├── ia.processamento
    │       ↓
    │   sysprotect.ia.processamento
    │       ↓
    │   App2 - Microservice IA
    │
    └── ia.resposta
            ↓
        sysprotect.ia.resposta
            ↓
        App1 - SysProtect
```

```
{
  "sguid": "550e8400-e29b-41d4-a716-446655440000",
  "receitaId": "...",
  "codigoReceita": "...",
  "hashConteudo": "...",
  "pacienteNome": "...",
  "medicoNome": "...",
  "medicamentos": []
}
```

```
{
  "sguid": "550e8400-e29b-41d4-a716-446655440000",
  "receitaId": "...",
  "codigoReceita": "...",
  "status": "FRAUDE",
  "fraude": true,
  "confianca": 0.97,
  "fraudes": [],
  "mensagem": "Receita apresenta indícios de fraude"
}
```

```
APP 1 - SysProtect
Controller
    ↓
Service
    ↓
RabbitMQ
    ↓
sysprotect.ia.processamento
    ↓
APP 2 - IA
Controller (@RabbitListener)
    ↓
Service
    ↓
Processa IA/OCR
    ↓
RabbitMQ
    ↓
sysprotect.ia.resposta
    ↓
APP 1
```

```
{
  "requestId": "uuid",
  "prescriptionId": "uuid",
  "imagePath": "receitas/2026/12/receita-123.png",
  "documentType": "UNKNOWN"
}
```

