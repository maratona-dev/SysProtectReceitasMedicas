package com.sysprotect.receitasmedicas.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record IaProcessamentoRequestDto(
        UUID sguid,
        @NotNull(message = "O ID da receita é obrigatório")
        UUID receitaId,
        @NotBlank(message = "O código da receita é obrigatório")
        String codigoReceita,
        String hashConteudo,
        LocalDateTime dataEmissao,
        LocalDate dataValidade,
        String assinaturaDigital,
        Boolean assinaturaValida,
        Boolean validadeOk,
        UUID pacienteId,
        String pacienteNome,
        String pacienteCpf,
        LocalDate pacienteDataNascimento,
        UUID medicoId,
        String medicoNome,
        String crm,
        String ufCrm,
        String especialidade,
        Boolean crmAtivo,
        UUID unidadeGestoraId,
        String unidadeGestoraCodigo,
        String unidadeGestoraNome,
        List<MedicamentoDto> medicamentos
) {

    public IaProcessamentoRequestDto comSguid(UUID identificador) {
        return new IaProcessamentoRequestDto(
                identificador,
                receitaId,
                codigoReceita,
                hashConteudo,
                dataEmissao,
                dataValidade,
                assinaturaDigital,
                assinaturaValida,
                validadeOk,
                pacienteId,
                pacienteNome,
                pacienteCpf,
                pacienteDataNascimento,
                medicoId,
                medicoNome,
                crm,
                ufCrm,
                especialidade,
                crmAtivo,
                unidadeGestoraId,
                unidadeGestoraCodigo,
                unidadeGestoraNome,
                medicamentos
        );
    }

    public IaProcessamentoRequestDto {
        assinaturaValida = Boolean.TRUE.equals(assinaturaValida);
        validadeOk = Boolean.TRUE.equals(validadeOk);
        crmAtivo = Boolean.TRUE.equals(crmAtivo);
    }

    public record MedicamentoDto(
            UUID medicamentoId,
            String nome,
            String codigoAnvisa,
            String principioAtivo,
            BigDecimal dosagemMaximaDiaria,
            String unidadeMedida,
            Boolean controlado,
            BigDecimal dosagemPrescrita,
            Integer quantidade,
            String posologia
    ) {

        public MedicamentoDto {
            controlado = Boolean.TRUE.equals(controlado);
        }
    }
}