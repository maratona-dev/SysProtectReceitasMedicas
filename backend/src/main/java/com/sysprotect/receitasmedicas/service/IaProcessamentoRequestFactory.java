package com.sysprotect.receitasmedicas.service;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.model.Medicamento;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.model.Paciente;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.ReceitaItem;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class IaProcessamentoRequestFactory {

    public IaProcessamentoRequestDto criar(Receita receita) {
        Paciente paciente = receita.getPaciente();
        Medico medico = receita.getMedico();
        UnidadeGestora unidade = receita.getUnidadeGestora();
        List<IaProcessamentoRequestDto.MedicamentoDto> medicamentos = receita.getItens().stream()
                .map(this::mapearMedicamento)
                .toList();

        return new IaProcessamentoRequestDto(
                null,
                receita.getId(),
                receita.getCodigoReceita(),
                receita.getHashConteudo(),
                receita.getDataEmissao(),
                receita.getDataValidade(),
                receita.getAssinaturaDigital(),
                Boolean.TRUE.equals(receita.getAssinaturaValida()),
                Boolean.TRUE.equals(receita.getValidadeOk()),
                paciente.getId(),
                paciente.getNome(),
                paciente.getCpf(),
                paciente.getDataNascimento(),
                medico.getId(),
                medico.getNome(),
                medico.getCrm(),
                medico.getUfCrm(),
                medico.getEspecialidade(),
                Boolean.TRUE.equals(medico.getCrmAtivo()),
                unidade.getId(),
                unidade.getCodigo(),
                unidade.getNome(),
                medicamentos
        );
    }

    private IaProcessamentoRequestDto.MedicamentoDto mapearMedicamento(ReceitaItem item) {
        Medicamento medicamento = item.getMedicamento();
        return new IaProcessamentoRequestDto.MedicamentoDto(
                medicamento.getId(),
                medicamento.getNome(),
                medicamento.getCodigoAnvisa(),
                medicamento.getPrincipioAtivo(),
                medicamento.getDosagemMaximaDiaria(),
                medicamento.getUnidadeMedida(),
                Boolean.TRUE.equals(medicamento.getControlado()),
                item.getDosagemPrescrita(),
                item.getQuantidade(),
                item.getPosologia()
        );
    }
}
