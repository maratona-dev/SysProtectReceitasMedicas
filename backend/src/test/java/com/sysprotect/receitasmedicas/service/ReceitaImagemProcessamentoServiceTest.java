package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import com.sysprotect.receitasmedicas.event.ReceitaImagemCriadaEvent;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.model.ReceitaProcessamento;
import com.sysprotect.receitasmedicas.repository.ReceitaProcessamentoRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ReceitaImagemProcessamentoService")
class ReceitaImagemProcessamentoServiceTest {

    @Mock private ReceitaProcessamentoRepository repository;
    @Mock private ImagemReceitaStorageService storageService;
    @Mock private OcrReceitaClient ocrClient;
    @Mock private IaProcessamentoService iaProcessamentoService;
    @Mock private ApplicationEventPublisher eventPublisher;

    private ReceitaImagemProcessamentoService service;
    private UUID receitaId;
    private ReceitaProcessamento processamento;

    @BeforeEach
    void configurar() {
        service = new ReceitaImagemProcessamentoService(repository, storageService, ocrClient,
                iaProcessamentoService, eventPublisher);
        receitaId = UUID.randomUUID();
        processamento = new ReceitaProcessamento();
        processamento.setImagemObjectKey("receitas/arquivo.png");
        processamento.setImagemNomeOriginal("receita.png");
        processamento.setImagemContentType("image/png");
    }

    @Test
    @DisplayName("Executa OCR e enfileira a análise da receita")
    void processaImagemComSucesso() {
        // Arrange
        ReceitaImagemCriadaEvent evento = new ReceitaImagemCriadaEvent(receitaId, "receitas/arquivo.png");
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.of(processamento));
        when(storageService.ler("receitas/arquivo.png")).thenReturn(new byte[] {1, 2});
        when(ocrClient.extrairTexto(new byte[] {1, 2}, "receita.png", "image/png"))
                .thenReturn("Texto da receita");
        // Act
        service.processar(evento);

        // Assert
        assertThat(processamento.getStatus()).isEqualTo(StatusProcessamentoReceita.IA_EM_ANDAMENTO);
        assertThat(processamento.getTextoOcr()).isEqualTo("Texto da receita");
        assertThat(processamento.getResultadoGemini()).isNull();
        assertThat(processamento.getTentativas()).isEqualTo(1);
        verify(repository, org.mockito.Mockito.times(2)).save(processamento);
        verify(iaProcessamentoService).enviarReceitaParaProcessamento(receitaId);
    }

    @Test
    @DisplayName("Não repete processamento já concluído")
    void ignoraMensagemDeReceitaJaConcluida() {
        // Arrange
        processamento.setStatus(StatusProcessamentoReceita.CONCLUIDO);
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.of(processamento));

        // Act
        service.processar(new ReceitaImagemCriadaEvent(receitaId, "receitas/arquivo.png"));

        // Assert
        verify(storageService, never()).ler(org.mockito.ArgumentMatchers.anyString());
        verify(repository, never()).save(processamento);
    }

    @Test
    @DisplayName("Marca falha quando o OCR não extrai texto")
    void marcaErroQuandoOcrRetornaTextoVazio() {
        // Arrange
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.of(processamento));
        when(storageService.ler("receitas/arquivo.png")).thenReturn(new byte[] {1});
        when(ocrClient.extrairTexto(new byte[] {1}, "receita.png", "image/png")).thenReturn(" ");

        // Act
        service.processar(new ReceitaImagemCriadaEvent(receitaId, "receitas/arquivo.png"));

        // Assert
        assertThat(processamento.getStatus()).isEqualTo(StatusProcessamentoReceita.ERRO);
        assertThat(processamento.getErroProcessamento()).isEqualTo("IllegalStateException");
        verify(iaProcessamentoService, never()).enviarReceitaParaProcessamento(receitaId);
    }

    @Test
    @DisplayName("Rejeita mensagem cuja imagem não corresponde à receita")
    void rejeitaObjectKeyDiferenteDoPersistido() {
        // Arrange
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.of(processamento));

        // Act & Assert
        assertThatThrownBy(() -> service.processar(new ReceitaImagemCriadaEvent(receitaId, "receitas/outra.png")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Reinicia processamento com falha e republica o evento")
    void reprocessaReceitaComErro() {
        // Arrange
        processamento.setStatus(StatusProcessamentoReceita.ERRO);
        processamento.setErroProcessamento("falha");
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.of(processamento));

        // Act
        service.reprocessar(receitaId);

        // Assert
        assertThat(processamento.getStatus()).isEqualTo(StatusProcessamentoReceita.PENDENTE);
        assertThat(processamento.getErroProcessamento()).isNull();
        verify(repository).save(processamento);
        verify(eventPublisher).publishEvent(new ReceitaImagemCriadaEvent(receitaId, "receitas/arquivo.png"));
    }

    @Test
    @DisplayName("Falha ao reprocessar receita sem cadastro de imagem")
    void reprocessaReceitaSemProcessamento() {
        // Arrange
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> service.reprocessar(receitaId))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("Consulta o estado e o resultado persistido da análise")
    void consultaResultadoPersistido() {
        // Arrange
        processamento.setStatus(StatusProcessamentoReceita.CONCLUIDO);
        processamento.setTextoOcr("texto lido");
        processamento.setResultadoGemini("resultado");
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.of(processamento));

        // Act
        var resposta = service.consultar(receitaId);

        // Assert
        assertThat(resposta.receitaId()).isEqualTo(receitaId);
        assertThat(resposta.status()).isEqualTo(StatusProcessamentoReceita.CONCLUIDO);
        assertThat(resposta.textoOcr()).isEqualTo("texto lido");
        assertThat(resposta.resultadoGemini()).isEqualTo("resultado");
    }

    @Test
    @DisplayName("Não cria outra análise enquanto a anterior está em andamento")
    void ignoraDuplicataComAnaliseEmAndamento() {
        processamento.setStatus(StatusProcessamentoReceita.IA_EM_ANDAMENTO);
        processamento.setTextoOcr("texto já lido");
        when(repository.findByReceitaId(receitaId)).thenReturn(Optional.of(processamento));

        service.processar(new ReceitaImagemCriadaEvent(receitaId, "receitas/arquivo.png"));

        verify(storageService, never()).ler(org.mockito.ArgumentMatchers.anyString());
        verify(iaProcessamentoService, never()).enviarReceitaParaProcessamento(receitaId);
    }
}
