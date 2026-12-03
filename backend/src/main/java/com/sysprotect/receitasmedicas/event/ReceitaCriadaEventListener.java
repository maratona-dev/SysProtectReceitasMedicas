package com.sysprotect.receitasmedicas.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;

@Component
public class ReceitaCriadaEventListener {
    private final IaProcessamentoService processamentoService;

    public ReceitaCriadaEventListener(IaProcessamentoService processamentoService) {
        this.processamentoService = processamentoService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoCriarReceita(IaProcessamentoRequestDto mensagem) {
        processamentoService.enviarParaProcessamento(mensagem);
    }
}
