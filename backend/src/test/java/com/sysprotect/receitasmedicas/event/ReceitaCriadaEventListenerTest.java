package com.sysprotect.receitasmedicas.event;

import static org.mockito.Mockito.verify;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ReceitaCriadaEventListener")
class ReceitaCriadaEventListenerTest {
    @Mock IaProcessamentoService processamentoService;
    @InjectMocks ReceitaCriadaEventListener listener;

    @Test
    @DisplayName("Encaminha para fila após confirmar a transação")
    void encaminhaMensagemParaProcessamento() {
        // Arrange
        IaProcessamentoRequestDto mensagem = new IaProcessamentoRequestDto(null, UUID.randomUUID(), "REC-1", "HASH", null, null, null,
                false, true, null, null, null, null, null, null, null, null, null, false,
                null, null, null, List.of());
        // Act
        listener.aoCriarReceita(mensagem);
        // Assert
        verify(processamentoService).enviarParaProcessamento(mensagem);
    }
}
