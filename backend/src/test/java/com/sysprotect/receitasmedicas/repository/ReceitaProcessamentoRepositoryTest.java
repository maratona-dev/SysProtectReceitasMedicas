package com.sysprotect.receitasmedicas.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.model.Paciente;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.ReceitaProcessamento;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
@DisplayName("Testes do ReceitaProcessamentoRepository")
class ReceitaProcessamentoRepositoryTest {

    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private MedicoRepository medicoRepository;
    @Autowired private UnidadeGestoraRepository unidadeGestoraRepository;
    @Autowired private ReceitaRepository receitaRepository;
    @Autowired private ReceitaProcessamentoRepository processamentoRepository;

    @Test
    @DisplayName("Localiza processamento pelo identificador da receita")
    void localizaProcessamentoPorReceita() {
        // Arrange
        Paciente paciente = new Paciente(null, "Paciente Teste", "12345678901", LocalDate.of(1980, 1, 1), true);
        Medico medico = new Medico(null, "Médico Teste", "CRM123", "SP", "Clínica", true);
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setCodigo("UG-TESTE");
        unidade.setNome("Unidade Teste");
        paciente = pacienteRepository.save(paciente);
        medico = medicoRepository.save(medico);
        unidade = unidadeGestoraRepository.save(unidade);

        Receita receita = new Receita();
        receita.setCodigoReceita("REC-TESTE");
        receita.setHashConteudo("HASH-TESTE");
        receita.setDataEmissao(LocalDateTime.now());
        receita.setDataValidade(LocalDate.now().plusDays(1));
        receita.setPaciente(paciente);
        receita.setMedico(medico);
        receita.setUnidadeGestora(unidade);
        receita = receitaRepository.saveAndFlush(receita);

        ReceitaProcessamento processamento = new ReceitaProcessamento();
        processamento.setReceita(receita);
        processamento.setImagemObjectKey("receitas/teste.png");
        processamento.setImagemContentType("image/png");
        processamentoRepository.saveAndFlush(processamento);

        // Act
        var encontrado = processamentoRepository.findByReceitaId(receita.getId());

        // Assert
        assertThat(encontrado).isPresent();
        assertThat(encontrado.orElseThrow().getImagemObjectKey()).isEqualTo("receitas/teste.png");
    }
}
