package com.sysprotect.receitasmedicas.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;

@Service
public class IaProcessamentoService2 {

    public IaResultadoResponseDto processar(
            IaProcessamentoRequestDto request) {

        boolean fraude = false;

        String status = "NORMAL";

        BigDecimal confianca = BigDecimal.valueOf(0.95);

        String mensagem = "Receita processada com sucesso";

        /*
         * Aqui futuramente entra:
         *
         * OCR
         * Inteligência Artificial
         * validação do CRM
         * validação do paciente
         * validação dos medicamentos
         * validação da dosagem
         * validação da assinatura
         * detecção de receita duplicada
         * detecção de receita adulterada
         * regras de fraude
         */

        if (!request.assinaturaValida()) {
            fraude = true;
            status = "FRAUDE";
            confianca = BigDecimal.valueOf(0.99);
            mensagem = "Assinatura da receita inválida";
        }

        if (!request.validadeOk()) {
            fraude = true;
            status = "FRAUDE";
            confianca = BigDecimal.valueOf(0.99);
            mensagem = "Receita fora da validade";
        }

        return new IaResultadoResponseDto(
                request.sguid(),
                request.receitaId(),
                request.codigoReceita(),
                status,
                fraude,
                confianca,
                List.of(),
                mensagem
        );
    }
}