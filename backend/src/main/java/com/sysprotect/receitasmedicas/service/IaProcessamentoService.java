package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;

@Service
public class IaProcessamentoService {

    private final RabbitTemplate rabbitTemplate;

    public IaProcessamentoService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public UUID enviarParaProcessamento(IaProcessamentoRequestDto request) {

        UUID sguid = request.sguid() != null
                ? request.sguid()
                : UUID.randomUUID();

        IaProcessamentoRequestDto mensagem = new IaProcessamentoRequestDto(
                sguid,
                request.receitaId(),
                request.codigoReceita(),
                request.hashConteudo(),
                request.dataEmissao(),
                request.dataValidade(),
                request.assinaturaDigital(),
                request.assinaturaValida(),
                request.validadeOk(),
                request.pacienteId(),
                request.pacienteNome(),
                request.pacienteCpf(),
                request.pacienteDataNascimento(),
                request.medicoId(),
                request.medicoNome(),
                request.crm(),
                request.ufCrm(),
                request.especialidade(),
                request.crmAtivo(),
                request.unidadeGestoraId(),
                request.unidadeGestoraCodigo(),
                request.unidadeGestoraNome(),
                request.medicamentos()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_IA,
                RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO,
                mensagem
        );

        return sguid;
    }
}