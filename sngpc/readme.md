# SNGPC — Geração e Transmissão de Arquivos XML

Integração para geração dos arquivos de **inventário e movimentação do SNGPC — Sistema Nacional de Gerenciamento de Produtos Controlados**, conforme os padrões definidos pela **Agência Nacional de Vigilância Sanitária — Anvisa**.

O sistema deve gerar os dados no formato **XML**, seguindo o schema oficial do SNGPC, e preparar o arquivo para transmissão à Anvisa.

---

## 📋 SNGPC

O **SNGPC — Sistema Nacional de Gerenciamento de Produtos Controlados** é utilizado para a escrituração eletrônica de medicamentos, produtos controlados, antimicrobianos e insumos sujeitos ao monitoramento da Anvisa.

A integração de sistemas de farmácias e drogarias deve respeitar o padrão XML definido pela Anvisa.

---

## 📦 Formato dos arquivos

Os dados de movimentação e inventário são enviados em arquivos XML.

Estrutura esperada para o pacote de transmissão:

```text
arquivo.zip
└── arquivo.xml
```

O `.zip` deve conter o arquivo XML de transmissão, sem subpastas.

### Exemplo

```text
sngpc-2026-12-01.zip
└── sngpc-2026-12-01.xml
```

---

## 🔄 Movimentações

As movimentações de medicamentos e insumos devem ser consolidadas no mesmo arquivo XML referente ao período.

Podem existir movimentações como:

- Entrada de medicamentos;
- Saída por venda;
- Transferências;
- Perdas;
- Devoluções;
- Outras movimentações previstas pelo layout oficial;
- Movimentações de antimicrobianos;
- Movimentações de insumos.

A Anvisa estabelece que os dados de medicamentos e insumos sejam transmitidos de forma conjunta no arquivo XML do período.

---

## 📅 Período de transmissão

O período de movimentação deve respeitar o intervalo definido pelo SNGPC.

Atualmente, a documentação da Anvisa estabelece transmissão referente a períodos de **1 a 7 dias consecutivos**, inclusive quando não houver movimentações no período.

Exemplo:

```text
Data inicial: 2026-11-25
Data final:   2026-12-01
```

Quantidade de dias:

```text
7 dias
```

---

## 🧾 Estrutura conceitual

A estrutura lógica da integração pode ser representada da seguinte forma:

```text
Sistema da Farmácia
        │
        ▼
Movimentações
        │
        ├── Entradas
        ├── Saídas
        ├── Devoluções
        ├── Perdas
        └── Outras movimentações
        │
        ▼
Gerador XML SNGPC
        │
        ▼
XML conforme XSD Anvisa
        │
        ▼
Compactação ZIP
        │
        ▼
API / Web / WebService SNGPC
        │
        ▼
Anvisa
        │
        ├── Recebido
        ├── Validado
        └── Aceito / Rejeitado
```

---

## 🗂️ Exemplo ilustrativo de XML

> **Atenção:** o XML abaixo é apenas ilustrativo para demonstrar a organização dos dados. Os nomes das tags, atributos, tipos e regras de validação devem seguir exatamente o layout oficial vigente da Anvisa.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<mensagemSNGPC>
    <cabecalho>
        <cnpjEmissor>00000000000191</cnpjEmissor>
        <dataInicio>2026-11-25</dataInicio>
        <dataFim>2026-12-01</dataFim>
    </cabecalho>

    <corpo>
        <medicamentos>

            <entradaNotaFiscal>
                <numeroNota>10452</numeroNota>
                <dataMovimentacao>2026-11-26</dataMovimentacao>
                <registroMS>1000000000000</registroMS>
                <lote>L2026A</lote>
                <quantidade>20</quantidade>
            </entradaNotaFiscal>

            <vendaAoConsumidor>
                <dataMovimentacao>2026-11-28</dataMovimentacao>
                <registroMS>1000000000000</registroMS>
                <lote>L2026A</lote>
                <quantidade>1</quantidade>
            </vendaAoConsumidor>

        </medicamentos>
    </corpo>
</mensagemSNGPC>
```

**Esse XML não deve ser utilizado diretamente em produção.** O sistema deve gerar o documento conforme o XSD e o guia oficial vigentes.

---

# 🔐 Validação do XML

Antes da transmissão, o sistema deve validar:

- Estrutura XML;
- Encoding;
- Tags obrigatórias;
- Tipos de dados;
- Campos obrigatórios;
- Valores permitidos;
- Datas;
- Identificação do estabelecimento;
- Dados do responsável técnico;
- Registro do medicamento;
- DCB para insumos;
- Lotes;
- Quantidades;
- Tipos de movimentação;
- Dados da receita;
- Número da notificação quando aplicável;
- Compatibilidade com o XSD oficial.

A Anvisa informa que arquivos que não estejam aderentes ao schema SNGPC podem ser rejeitados durante o processamento.

---

# 💊 Registro de medicamentos

O número de registro do medicamento utilizado na escrituração deve seguir as regras definidas pela Anvisa.

Para medicamentos, a documentação do SNGPC utiliza registro com **13 dígitos**.

Para insumos farmacêuticos, a escrituração utiliza a **DCB — Denominação Comum Brasileira**, conforme as regras do SNGPC.

---

# 🧑‍⚕️ Tipos de receituário

O SNGPC possui regras específicas para identificação do tipo de receituário.

Entre os tipos documentados pela Anvisa estão:

| Código | Tipo |
|---:|---|
| 1 | Receita de Controle Especial em 2 vias |
| 2 | Notificação de Receita B |
| 3 | Notificação de Receita Especial |
| 4 | Notificação de Receita A |

Para determinados tipos de receituário, o XML deve informar também o número da notificação correspondente.

---

# 🔢 Número da Notificação de Receita

A Anvisa atualizou o SNGPC para aceitar a numeração completa das Notificações de Receita emitidas pelo **SNCR — Sistema Nacional de Controle de Receituários**.

O campo:

```text
numeroNotificacaoMedicamento
```

passou a aceitar números com **14 dígitos** quando aplicável.

O XSD atualizado pode ser consultado diretamente no endereço oficial:

**XSD SNGPC — Tipos Simples**

https://sngpc.anvisa.gov.br/schema/sngpcSimpleTypes.xsd

---

# 🧪 Antimicrobianos

A integração também contempla a escrituração de medicamentos contendo antimicrobianos.

A Anvisa disponibilizou atualização do guia de geração do XML para contemplar, entre outras alterações, prescrições de antimicrobianos realizadas por profissionais de enfermagem quando houver amparo legal.

---

# 📤 Formas de transmissão

O SNGPC disponibiliza diferentes formas de transmissão dos arquivos.

## Portal Web

O arquivo XML pode ser enviado pelo ambiente do SNGPC.

**SNGPC:**

https://sngpc.anvisa.gov.br

---

## API

A Anvisa disponibilizou uma nova API para desenvolvedores em 2025.

A documentação da API está disponível no Swagger:

https://sngpc-api.anvisa.gov.br/swagger/index.html

A nova API permite automatizar o processo de envio dos arquivos XML pelos sistemas das farmácias e drogarias.

---

## WebService

O SNGPC também possui documentação relacionada ao WebService legado.

A Anvisa informou em novembro de 2026 que o WebService voltou a estar disponível após manutenção.

Para novos desenvolvimentos, deve-se verificar a documentação atual e priorizar as interfaces oficialmente recomendadas pela Anvisa.

---

# 🔗 Layout oficial atual

## Portal de desenvolvedores SNGPC

**Documentação oficial da Anvisa:**

https://www.gov.br/anvisa/pt-br/assuntos/fiscalizacao-e-monitoramento/sngpc/desenvolvedores

O portal contém materiais para desenvolvedores, incluindo:

- Guia de geração do XML;
- XSD;
- Tipos simples;
- Tipos complexos;
- Mensagens;
- Operações;
- Documentação de integração;
- Inventário;
- API;
- Informações de homologação e produção.


---

## 📘 Guia de geração do XML — versão atual

A versão mais recente localizada na documentação oficial é:

**Guia para geração do padrão de transmissão SNGPC — Versão 2.3**

**Brasília, setembro de 2025**

Documento oficial:

https://www.gov.br/anvisa/pt-br/assuntos/fiscalizacao-e-monitoramento/sngpc/informes/GuiaSNGPC.pdf


---

## 🧩 XSD oficial

O XSD é a referência para validação estrutural do XML.

### Tipos simples

https://sngpc.anvisa.gov.br/schema/sngpcSimpleTypes.xsd

A Anvisa atualizou esse schema para suportar a numeração completa de 14 dígitos das notificações emitidas pelo SNCR.

### Portal de schemas e documentação

https://www.gov.br/anvisa/pt-br/assuntos/fiscalizacao-e-monitoramento/sngpc/desenvolvedores

---

# 🛠️ Arquitetura sugerida

Para uma aplicação Java/Spring responsável pela integração com o SNGPC:

```text
src/main/java
└── com.seuprojeto.sngpc
    │
    ├── controller
    │
    ├── service
    │   ├── SngpcXmlService
    │   ├── SngpcValidationService
    │   └── SngpcTransmissionService
    │
    ├── dto
    │   ├── request
    │   └── response
    │
    ├── model
    │
    ├── mapper
    │
    ├── repository
    │
    ├── xml
    │   ├── generator
    │   ├── validator
    │   └── model
    │
    ├── integration
    │   └── sngpc
    │
    └── exception
```

---

# ⚙️ Fluxo recomendado

```text
1. Registrar movimentações
          ↓
2. Selecionar período
          ↓
3. Consolidar medicamentos + insumos
          ↓
4. Gerar XML
          ↓
5. Validar XML contra XSD
          ↓
6. Aplicar regras de negócio
          ↓
7. Gerar ZIP
          ↓
8. Transmitir ao SNGPC
          ↓
9. Registrar protocolo/status
          ↓
10. Consultar processamento
          ↓
11. Registrar ACEITO ou REJEITADO
```

---

# 🚨 Status da transmissão

O processamento do arquivo ocorre em etapas.

```text
RECEBIDO
   ↓
VALIDADO
   ↓
ACEITO
```

Ou:

```text
RECEBIDO
   ↓
VALIDADO
   ↓
REJEITADO
```

O status