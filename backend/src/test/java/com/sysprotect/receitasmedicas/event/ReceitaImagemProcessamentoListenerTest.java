package com.sysprotect.receitasmedicas.event;

import static org.mockito.Mockito.verify;

import com.sysprotect.receitasmedicas.service.ReceitaImagemProcessamentoService;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ReceitaImagemProcessamentoListener")
class ReceitaImagemProcessamentoListenerTest {

    @Mock private ReceitaImagemProcessamentoService processamentoService;

    @Test
    @DisplayName("Encaminha mensagem recebida pela fila para o serviço de processamento")
    void encaminhaMensagemParaProcessamento() {
        // Arrange
        ReceitaImagemProcessamentoListener listener = new ReceitaImagemProcessamentoListener(processamentoService);
        ReceitaImagemCriadaEvent evento = new ReceitaImagemCriadaEvent(UUID.randomUUID(), "receitas/imagem.png");

        // Act
        listener.receber(evento);

        // Assert
        verify(processamentoService).processar(evento);
    }
}
