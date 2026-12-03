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
        boolean assinaturaValida,
        boolean validadeOk,
        UUID pacienteId,
        String pacienteNome,
        String pacienteCpf,
        LocalDate pacienteDataNascimento,
        UUID medicoId,
        String medicoNome,
        String crm,
        String ufCrm,
        String especialidade,
        boolean crmAtivo,
        UUID unidadeGestoraId,
        String unidadeGestoraCodigo,
        String unidadeGestoraNome,
        List<MedicamentoDto> medicamentos
) {

    public record MedicamentoDto(
            UUID medicamentoId,
            String nome,
            String codigoAnvisa,
            String principioAtivo,
            BigDecimal dosagemMaximaDiaria,
            String unidadeMedida,
            boolean controlado,
            BigDecimal dosagemPrescrita,
            Integer quantidade,
            String posologia
    ) {
    }
}