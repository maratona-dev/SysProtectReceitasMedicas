package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.model.ReceitaProcessamento;
import com.sysprotect.receitasmedicas.repository.ReceitaProcessamentoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes da análise Gemini para triagem de fraude")
class GeminiFraudAnalysisServiceTest {

    @Mock
    private GoogleGenAiAnalysisService googleGenAiAnalysisService;
    @Mock
    private ReceitaProcessamentoRepository receitaProcessamentoRepository;
    @Mock
    private ImagemReceitaStorageService imagemReceitaStorageService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    @DisplayName("Converte resposta estruturada e não envia identificação do paciente")
    void converteResultadoEEnviaSomenteDadosNecessarios() {
        GeminiFraudAnalysisService service =
                novoService();
        IaProcessamentoRequestDto request = novaSolicitacao();
        when(googleGenAiAnalysisService.analisarDadosReceita(anyString()))
                .thenReturn("""
                        ```json
                        {
                          "fraude": true,
                          "confianca": 0.97,
                          "fraudes": [{
                            "codigo": "VALIDADE",
                            "descricao": "Receita vencida",
                            "severidade": 3,
                            "evidencia": "Data de validade anterior à data atual"
                          }],
                          "mensagem": "Revisão humana necessária"
                        }
                        ```
                        """);

        IaResultadoResponseDto resultado = service.analisar(request);

        assertThat(resultado.sguid()).isEqualTo(request.sguid());
        assertThat(resultado.receitaId()).isEqualTo(request.receitaId());
        assertThat(resultado.status()).isEqualTo("FRAUDE_A_CONFIRMAR");
        assertThat(resultado.fraude()).isTrue();
        assertThat(resultado.confianca()).isEqualByComparingTo("0.97");
        assertThat(resultado.fraudes()).hasSize(1);

        ArgumentCaptor<String> contextoCaptor = ArgumentCaptor.forClass(String.class);
        verify(googleGenAiAnalysisService).analisarDadosReceita(contextoCaptor.capture());
        assertThat(contextoCaptor.getValue())
                .contains("Dipirona")
                .doesNotContain("Paciente Confidencial")
                .doesNotContain("12345678901")
                .doesNotContain("assinatura-secreta")
                .doesNotContain("UNIDADE RESTRITA")
                .doesNotContain("hash-identificador");
    }

    @Test
    @DisplayName("Rejeita resultado Gemini sem evidências para uma suspeita")
    void rejeitaSuspeitaSemEvidencias() {
        GeminiFraudAnalysisService service =
                novoService();
        when(googleGenAiAnalysisService.analisarDadosReceita(anyString()))
                .thenReturn("""
                        {"fraude":true,"confianca":0.97,"fraudes":[],"mensagem":"Fraude"}
                        """);

        assertThatThrownBy(() -> service.analisar(novaSolicitacao()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("inconsistente com as evidências");
    }

    @Test
    @DisplayName("Rejeita valor de confiança fora do intervalo")
    void rejeitaConfiancaInvalida() {
        GeminiFraudAnalysisService service =
                novoService();
        when(googleGenAiAnalysisService.analisarDadosReceita(anyString()))
                .thenReturn("""
                        {"fraude":false,"confianca":1.2,"fraudes":[],"mensagem":"Sem inconsistências"}
                        """);

        assertThatThrownBy(() -> service.analisar(novaSolicitacao()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("fora do intervalo");
    }

    @Test
    @DisplayName("Envia ao Gemini o OCR e a imagem carregada do MinIO")
    void enviaImagemEOcrParaAnaliseMultimodal() {
        GeminiFraudAnalysisService service = novoService();
        IaProcessamentoRequestDto request = novaSolicitacao();
        ReceitaProcessamento processamento = new ReceitaProcessamento();
        processamento.setImagemObjectKey("receitas/arquivo.png");
        processamento.setImagemContentType("image/png");
        processamento.setTextoOcr("OCR extraído da receita");
        when(receitaProcessamentoRepository.findByReceitaId(request.receitaId()))
                .thenReturn(Optional.of(processamento));
        when(imagemReceitaStorageService.ler("receitas/arquivo.png")).thenReturn(new byte[] {1, 2, 3});
        when(googleGenAiAnalysisService.analisarImagemReceita(any(), any(), eq("image/png")))
                .thenReturn("""
                        {"fraude":false,"confianca":0.0,"fraudes":[],"mensagem":"Sem divergências visíveis"}
                        """);

        IaResultadoResponseDto resultado = service.analisar(request);

        assertThat(resultado.status()).isEqualTo("NORMAL");
        ArgumentCaptor<String> contextoCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<byte[]> imagemCaptor = ArgumentCaptor.forClass(byte[].class);
        verify(googleGenAiAnalysisService).analisarImagemReceita(
                contextoCaptor.capture(), imagemCaptor.capture(), eq("image/png"));
        assertThat(contextoCaptor.getValue())
                .contains("OCR extraído da receita")
                .contains("dados_estruturados");
        assertThat(imagemCaptor.getValue()).containsExactly(1, 2, 3);
        verify(imagemReceitaStorageService).ler("receitas/arquivo.png");
    }

    @Test
    @DisplayName("Classifica evidência de baixa confiança como suspeita")
    void classificaSuspeitaComBaixaConfianca() {
        GeminiFraudAnalysisService service = novoService();
        when(googleGenAiAnalysisService.analisarDadosReceita(anyString()))
                .thenReturn("""
                        {"fraude":true,"confianca":0.79,"fraudes":[{
                          "codigo":"DIVERGENCIA","descricao":"Divergência visível",
                          "severidade":2,"evidencia":"Texto não coincide com o cadastro"
                        }],"mensagem":"Revisão humana necessária"}
                        """);

        assertThat(service.analisar(novaSolicitacao()).status()).isEqualTo("SUSPEITA");
    }

    private GeminiFraudAnalysisService novoService() {
        return new GeminiFraudAnalysisService(
                googleGenAiAnalysisService,
                receitaProcessamentoRepository,
                imagemReceitaStorageService,
                objectMapper);
    }

    private IaProcessamentoRequestDto novaSolicitacao() {
        return new IaProcessamentoRequestDto(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "REC-IA-001",
                "hash-identificador",
                LocalDateTime.of(2026, 5, 1, 10, 0),
                LocalDate.of(2026, 6, 1),
                "assinatura-secreta",
                false,
                true,
                UUID.randomUUID(),
                "Paciente Confidencial",
                "12345678901",
                LocalDate.of(1980, 1, 1),
                UUID.randomUUID(),
                "Dra. Teste",
                "12345",
                "SP",
                "Clínica",
                true,
                UUID.randomUUID(),
                "UG-001",
                "UNIDADE RESTRITA",
                List.of(new IaProcessamentoRequestDto.MedicamentoDto(
                        UUID.randomUUID(),
                        "Dipirona",
                        "123",
                        "Dipirona",
                        new BigDecimal("4.0"),
                        "mg",
                        false,
                        new BigDecimal("1.0"),
                        10,
                        "Tomar conforme orientação"
                ))
        );
    }
}
