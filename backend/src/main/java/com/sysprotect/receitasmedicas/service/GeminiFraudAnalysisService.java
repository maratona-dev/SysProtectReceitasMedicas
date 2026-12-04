package com.sysprotect.receitasmedicas.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.model.ReceitaProcessamento;
import com.sysprotect.receitasmedicas.repository.ReceitaProcessamentoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "google.genai", name = "enabled", havingValue = "true")
public class GeminiFraudAnalysisService {

    private final GoogleGenAiAnalysisService googleGenAiAnalysisService;
    private final ReceitaProcessamentoRepository receitaProcessamentoRepository;
    private final ImagemReceitaStorageService imagemReceitaStorageService;
    private final ObjectMapper objectMapper;

    public GeminiFraudAnalysisService(
            GoogleGenAiAnalysisService googleGenAiAnalysisService,
            ReceitaProcessamentoRepository receitaProcessamentoRepository,
            ImagemReceitaStorageService imagemReceitaStorageService,
            ObjectMapper objectMapper) {
        this.googleGenAiAnalysisService = googleGenAiAnalysisService;
        this.receitaProcessamentoRepository = receitaProcessamentoRepository;
        this.imagemReceitaStorageService = imagemReceitaStorageService;
        this.objectMapper = objectMapper;
    }

    public IaResultadoResponseDto analisar(IaProcessamentoRequestDto request) {
        if (request == null || request.sguid() == null || request.receitaId() == null) {
            throw new IllegalArgumentException("A solicitação precisa conter sguid e receitaId.");
        }

        String contextoJson = serializarContexto(contextoDaReceita(request));
        Optional<ReceitaProcessamento> processamentoImagem =
                receitaProcessamentoRepository.findByReceitaId(request.receitaId());
        String textoResultado;
        if (processamentoImagem.isPresent()) {
            ReceitaProcessamento imagem = processamentoImagem.get();
            if (imagem.getTextoOcr() == null || imagem.getTextoOcr().isBlank()) {
                throw new IllegalStateException("A receita com imagem ainda não possui resultado OCR.");
            }
            String contextoComOcr = serializarContextoComOcr(contextoJson, imagem.getTextoOcr());
            byte[] imagemBytes = imagemReceitaStorageService.ler(imagem.getImagemObjectKey());
            textoResultado = googleGenAiAnalysisService.analisarImagemReceita(
                    contextoComOcr, imagemBytes, imagem.getImagemContentType());
        } else {
            textoResultado = googleGenAiAnalysisService.analisarDadosReceita(contextoJson);
        }
        ResultadoGemini resultado = desserializarResultado(textoResultado);
        validarResultado(resultado);

        List<IaResultadoResponseDto.FraudeDto> fraudes = resultado.fraudes().stream()
                .map(fraude -> new IaResultadoResponseDto.FraudeDto(
                        null,
                        fraude.codigo(),
                        fraude.descricao(),
                        fraude.severidade(),
                        fraude.evidencia()))
                .toList();

        return new IaResultadoResponseDto(
                request.sguid(),
                request.receitaId(),
                request.codigoReceita(),
                situacao(resultado),
                resultado.fraude(),
                resultado.confianca(),
                fraudes,
                resultado.mensagem()
        );
    }

    private ContextoReceita contextoDaReceita(IaProcessamentoRequestDto request) {
        List<MedicamentoAnalise> medicamentos = request.medicamentos() == null
                ? List.of()
                : request.medicamentos().stream()
                        .map(medicamento -> new MedicamentoAnalise(
                                medicamento.nome(),
                                medicamento.codigoAnvisa(),
                                medicamento.principioAtivo(),
                                medicamento.dosagemMaximaDiaria(),
                                medicamento.unidadeMedida(),
                                medicamento.controlado(),
                                medicamento.dosagemPrescrita(),
                                medicamento.quantidade(),
                                medicamento.posologia()))
                        .toList();

        return new ContextoReceita(
                request.dataEmissao(),
                request.dataValidade(),
                request.validadeOk(),
                request.assinaturaValida() ? "VALIDADA" : "NAO_VALIDADA",
                request.crm(),
                request.ufCrm(),
                request.especialidade(),
                request.crmAtivo() ? "ATIVO" : "NAO_CONFIRMADO",
                medicamentos
        );
    }

    private String serializarContexto(ContextoReceita contexto) {
        try {
            return objectMapper.writeValueAsString(contexto);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Não foi possível preparar os dados da receita para análise.", exception);
        }
    }

    private String serializarContextoComOcr(String contextoJson, String textoOcr) {
        try {
            ObjectNode entrada = objectMapper.createObjectNode();
            entrada.set("dados_estruturados", objectMapper.readTree(contextoJson));
            entrada.put("texto_ocr_nao_confiavel", textoOcr);
            return objectMapper.writeValueAsString(entrada);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Não foi possível preparar a imagem e o OCR para análise.", exception);
        }
    }

    private String situacao(ResultadoGemini resultado) {
        return SituacaoAnalise.classificar(resultado.fraude(), resultado.confianca()).name();
    }

    private ResultadoGemini desserializarResultado(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalStateException("Gemini retornou uma análise vazia.");
        }
        try {
            return objectMapper.reader()
                    .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .forType(ResultadoGemini.class)
                    .readValue(removerCercaMarkdown(texto));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Gemini retornou uma análise fora do formato JSON esperado.", exception);
        }
    }

    private String removerCercaMarkdown(String texto) {
        String resultado = texto.trim();
        if (!resultado.startsWith("```")) {
            return resultado;
        }

        int inicioJson = resultado.indexOf('\n');
        int fimJson = resultado.lastIndexOf("```");
        if (inicioJson < 0 || fimJson <= inicioJson) {
            throw new IllegalStateException("Gemini retornou um bloco JSON inválido.");
        }
        return resultado.substring(inicioJson + 1, fimJson).trim();
    }

    private void validarResultado(ResultadoGemini resultado) {
        if (resultado.fraude() == null
                || resultado.confianca() == null
                || resultado.fraudes() == null
                || resultado.mensagem() == null
                || resultado.mensagem().isBlank()) {
            throw new IllegalStateException("Gemini retornou campos obrigatórios ausentes.");
        }
        if (resultado.confianca().compareTo(BigDecimal.ZERO) < 0
                || resultado.confianca().compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalStateException("Gemini retornou confiança fora do intervalo de 0 a 1.");
        }
        if ((resultado.fraude() && resultado.fraudes().isEmpty())
                || (!resultado.fraude() && !resultado.fraudes().isEmpty())) {
            throw new IllegalStateException("Gemini retornou uma suspeita inconsistente com as evidências.");
        }
        resultado.fraudes().forEach(fraude -> {
            if (fraude == null
                    || fraude.codigo() == null || fraude.codigo().isBlank()
                    || fraude.descricao() == null || fraude.descricao().isBlank()
                    || fraude.evidencia() == null || fraude.evidencia().isBlank()
                    || fraude.severidade() == null
                    || fraude.severidade() < 1
                    || fraude.severidade() > 5) {
                throw new IllegalStateException("Gemini retornou uma inconsistência sem evidências válidas.");
            }
        });
    }

    public record ResultadoGemini(
            Boolean fraude,
            BigDecimal confianca,
            List<FraudeGemini> fraudes,
            String mensagem) {
    }

    public record FraudeGemini(
            String codigo,
            String descricao,
            Integer severidade,
            String evidencia) {
    }

    public record ContextoReceita(
            LocalDateTime dataEmissao,
            LocalDate dataValidade,
            Boolean validadeOk,
            String statusAssinatura,
            String crm,
            String ufCrm,
            String especialidade,
            String statusCrm,
            List<MedicamentoAnalise> medicamentos) {
    }

    public record MedicamentoAnalise(
            String nome,
            String codigoAnvisa,
            String principioAtivo,
            BigDecimal dosagemMaximaDiaria,
            String unidadeMedida,
            Boolean controlado,
            BigDecimal dosagemPrescrita,
            Integer quantidade,
            String posologia) {
    }
}
