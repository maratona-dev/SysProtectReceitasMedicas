package com.sysprotect.receitasmedicas.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.sysprotect.receitasmedicas.enums.CategoriaFraude;

@DisplayName("Testes dos modelos")
class ModelTest {

    private final UUID id = UUID.randomUUID();
    private final UUID outroId = UUID.randomUUID();

    @Test
    @DisplayName("Deve acessar e atualizar os dados do usuário")
    void deveAcessarDadosDoUsuario() {
        // Arrange
        AppUser usuario = new AppUser("ana", "hash", "Ana Silva");
        RoleModel role = new RoleModel("ROLE_USER");
        UnidadeGestora unidade = new UnidadeGestora();

        // Act
        usuario.setId(id);
        usuario.setUsername("ana.silva");
        usuario.setPassword("novo-hash");
        usuario.setFullName("Ana S.");
        usuario.setEnabled(false);
        usuario.setMfaEnabled(true);
        usuario.setTotpSecretEncrypted("encrypted-totp-secret");
        usuario.setMfaLastAcceptedTimeStep(42L);
        usuario.setRoles(Set.of(role));
        usuario.setUnidadesGestoras(Set.of(unidade));

        // Assert
        assertThat(usuario.getId()).isEqualTo(id);
        assertThat(usuario.getUsername()).isEqualTo("ana.silva");
        assertThat(usuario.getPassword()).isEqualTo("novo-hash");
        assertThat(usuario.getFullName()).isEqualTo("Ana S.");
        assertThat(usuario.isEnabled()).isFalse();
        assertThat(usuario.isMfaEnabled()).isTrue();
        assertThat(usuario.getTotpSecretEncrypted()).isEqualTo("encrypted-totp-secret");
        assertThat(usuario.getMfaLastAcceptedTimeStep()).isEqualTo(42L);
        assertThat(usuario.getRoles()).containsExactly(role);
        assertThat(usuario.getUnidadesGestoras()).containsExactly(unidade);
        assertThat(new AppUser("ana", "hash", "Ana Silva").isEnabled()).isTrue();
        AppUser mesmoUsuario = new AppUser("outra", "x", "Outro");
        mesmoUsuario.setId(id);
        assertThat(usuario).isEqualTo(mesmoUsuario);
        assertThat(usuario).isNotEqualTo("outro tipo");
        assertThat(usuario.hashCode()).isEqualTo(id.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados da role")
    void deveAcessarDadosDaRole() {
        // Arrange
        RoleModel role = new RoleModel("ROLE_USER", false);

        // Act
        role.setId(id);
        role.setName("ROLE_ADMIN");
        role.setEnabled(true);

        // Assert
        assertThat(role.getId()).isEqualTo(id);
        assertThat(role.getName()).isEqualTo("ROLE_ADMIN");
        assertThat(role.isEnabled()).isTrue();
        assertThat(new RoleModel("ROLE_USER").isEnabled()).isTrue();
        RoleModel mesmaRole = new RoleModel("ROLE_ADMIN");
        mesmaRole.setId(id);
        RoleModel outraRole = new RoleModel("ROLE_ADMIN");
        outraRole.setId(outroId);
        assertThat(role).isEqualTo(mesmaRole);
        assertThat(role).isNotEqualTo(outraRole);
        assertThat(role).isNotEqualTo("outro tipo");
        assertThat(role.hashCode()).isEqualTo(id.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do paciente")
    void deveAcessarDadosDoPaciente() {
        // Arrange
        Paciente paciente = new Paciente(id, "Ana", "12345678901", LocalDate.of(1990, 1, 1), null);
        Receita receita = new Receita();

        // Act
        paciente.setId(outroId);
        paciente.setNome("Ana Silva");
        paciente.setCpf("10987654321");
        paciente.setDataNascimento(LocalDate.of(1991, 2, 3));
        paciente.setAtivo(false);
        paciente.setReceitas(List.of(receita));

        // Assert
        assertThat(paciente.getId()).isEqualTo(outroId);
        assertThat(paciente.getNome()).isEqualTo("Ana Silva");
        assertThat(paciente.getCpf()).isEqualTo("10987654321");
        assertThat(paciente.getDataNascimento()).isEqualTo(LocalDate.of(1991, 2, 3));
        assertThat(paciente.getAtivo()).isFalse();
        assertThat(paciente.getReceitas()).containsExactly(receita);
        assertThat(paciente.getAtivo()).isFalse();
        assertThat(new Paciente(null, "Ana", "12345678901", LocalDate.now(), null).getAtivo()).isTrue();
        assertThat(paciente).isEqualTo(new Paciente(outroId, "x", "x", LocalDate.now(), true));
        assertThat(paciente).isNotEqualTo(new Paciente(id, "x", "x", LocalDate.now(), true));
        assertThat(paciente).isNotEqualTo("outro tipo");
        assertThat(paciente.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do médico")
    void deveAcessarDadosDoMedico() {
        // Arrange
        Medico medico = new Medico(id, "Dr. A", "123", "SP", "Clínica", null);
        Receita receita = new Receita();

        // Act
        medico.setId(outroId);
        medico.setNome("Dra. Ana");
        medico.setCrm("456");
        medico.setUfCrm("RJ");
        medico.setEspecialidade("Cardiologia");
        medico.setCrmAtivo(false);
        medico.setReceitas(List.of(receita));

        // Assert
        assertThat(medico.getId()).isEqualTo(outroId);
        assertThat(medico.getNome()).isEqualTo("Dra. Ana");
        assertThat(medico.getCrm()).isEqualTo("456");
        assertThat(medico.getUfCrm()).isEqualTo("RJ");
        assertThat(medico.getEspecialidade()).isEqualTo("Cardiologia");
        assertThat(medico.getCrmAtivo()).isFalse();
        assertThat(medico.getReceitas()).containsExactly(receita);
        assertThat(new Medico(null, "A", "1", "SP", null, null).getCrmAtivo()).isTrue();
        assertThat(medico).isEqualTo(new Medico(outroId, "x", "x", "x", null, true));
        assertThat(medico).isNotEqualTo(new Medico(id, "x", "x", "x", null, true));
        assertThat(medico).isNotEqualTo("outro tipo");
        assertThat(medico.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do medicamento")
    void deveAcessarDadosDoMedicamento() {
        // Arrange
        Medicamento medicamento = new Medicamento(
                id, "A", "ANVISA-1", "Ativo A", BigDecimal.ONE, "mg", null, null
        );

        // Act
        medicamento.setId(outroId);
        medicamento.setNome("Medicamento B");
        medicamento.setCodigoAnvisa("ANVISA-2");
        medicamento.setPrincipioAtivo("Ativo B");
        medicamento.setDosagemMaximaDiaria(new BigDecimal("20.00"));
        medicamento.setUnidadeMedida("ml");
        medicamento.setControlado(true);
        medicamento.setAtivo(false);

        // Assert
        assertThat(medicamento.getId()).isEqualTo(outroId);
        assertThat(medicamento.getNome()).isEqualTo("Medicamento B");
        assertThat(medicamento.getCodigoAnvisa()).isEqualTo("ANVISA-2");
        assertThat(medicamento.getPrincipioAtivo()).isEqualTo("Ativo B");
        assertThat(medicamento.getDosagemMaximaDiaria()).isEqualByComparingTo("20.00");
        assertThat(medicamento.getUnidadeMedida()).isEqualTo("ml");
        assertThat(medicamento.getControlado()).isTrue();
        assertThat(medicamento.getAtivo()).isFalse();
        Medicamento padrao = new Medicamento(null, "A", null, "A", null, null, null, null);
        assertThat(padrao.getControlado()).isFalse();
        assertThat(padrao.getAtivo()).isTrue();
        Medicamento mesmoMedicamento = new Medicamento(outroId, "x", null, "x", null, null, false, true);
        Medicamento outroMedicamento = new Medicamento(id, "x", null, "x", null, null, false, true);
        assertThat(medicamento).isEqualTo(mesmoMedicamento);
        assertThat(medicamento).isNotEqualTo(outroMedicamento);
        assertThat(medicamento).isNotEqualTo("outro tipo");
        assertThat(medicamento.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados da unidade gestora")
    void deveAcessarDadosDaUnidadeGestora() {
        // Arrange
        UnidadeGestora unidade = new UnidadeGestora();

        // Act
        unidade.setId(id);
        unidade.setCodigo("UG-001");
        unidade.setNome("Unidade Central");
        unidade.setDescricao("Descrição");
        unidade.setAtivo(false);

        // Assert
        assertThat(unidade.getId()).isEqualTo(id);
        assertThat(unidade.getCodigo()).isEqualTo("UG-001");
        assertThat(unidade.getNome()).isEqualTo("Unidade Central");
        assertThat(unidade.getDescricao()).isEqualTo("Descrição");
        assertThat(unidade.getAtivo()).isFalse();
        assertThat(new UnidadeGestora().getAtivo()).isTrue();
        UnidadeGestora mesmaUnidade = new UnidadeGestora();
        mesmaUnidade.setId(id);
        UnidadeGestora outraUnidade = new UnidadeGestora();
        outraUnidade.setId(outroId);
        assertThat(unidade).isEqualTo(mesmaUnidade);
        assertThat(unidade).isNotEqualTo(outraUnidade);
        assertThat(unidade).isNotEqualTo("outro tipo");
        assertThat(unidade.hashCode()).isEqualTo(id.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do tipo de fraude")
    void deveAcessarDadosDoTipoFraude() {
        // Arrange
        TipoFraude tipo = new TipoFraude(id, CategoriaFraude.RECEITA_VENCIDA, "Vencida", null);
        Fraude fraude = new Fraude();
        CondicaoTeste condicao = new CondicaoTeste();

        // Act
        tipo.setId(outroId);
        tipo.setCodigo(CategoriaFraude.ASSINATURA_INVALIDA);
        tipo.setDescricao("Assinatura inválida");
        tipo.setSeveridade(5);
        tipo.setFraudes(List.of(fraude));
        tipo.setCondicoesTeste(List.of(condicao));

        // Assert
        assertThat(tipo.getId()).isEqualTo(outroId);
        assertThat(tipo.getCodigo()).isEqualTo(CategoriaFraude.ASSINATURA_INVALIDA);
        assertThat(tipo.getDescricao()).isEqualTo("Assinatura inválida");
        assertThat(tipo.getSeveridade()).isEqualTo(5);
        assertThat(tipo.getFraudes()).containsExactly(fraude);
        assertThat(tipo.getCondicoesTeste()).containsExactly(condicao);
        assertThat(new TipoFraude(null, CategoriaFraude.RECEITA_VENCIDA, "x", null).getSeveridade()).isEqualTo(1);
        TipoFraude mesmoTipo = new TipoFraude(outroId, CategoriaFraude.RECEITA_VENCIDA, "x", 1);
        TipoFraude outroTipo = new TipoFraude(id, CategoriaFraude.RECEITA_VENCIDA, "x", 1);
        assertThat(tipo).isEqualTo(mesmoTipo);
        assertThat(tipo).isNotEqualTo(outroTipo);
        assertThat(tipo).isNotEqualTo("outro tipo");
        assertThat(tipo.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados da condição de teste")
    void deveAcessarDadosDaCondicaoTeste() {
        // Arrange
        TipoFraude tipo = new TipoFraude();
        CondicaoTeste condicao = new CondicaoTeste(id, tipo, "campo", "EQUALS", "true", null);
        CenarioTeste cenario = new CenarioTeste();

        // Act
        condicao.setId(outroId);
        condicao.setTipoFraude(tipo);
        condicao.setCampoAlvo("assinaturaValida");
        condicao.setOperador("EQUALS");
        condicao.setValorEsperado("false");
        condicao.setAtiva(false);
        condicao.setCenariosTeste(List.of(cenario));

        // Assert
        assertThat(condicao.getId()).isEqualTo(outroId);
        assertThat(condicao.getTipoFraude()).isSameAs(tipo);
        assertThat(condicao.getCampoAlvo()).isEqualTo("assinaturaValida");
        assertThat(condicao.getOperador()).isEqualTo("EQUALS");
        assertThat(condicao.getValorEsperado()).isEqualTo("false");
        assertThat(condicao.getAtiva()).isFalse();
        assertThat(condicao.getCenariosTeste()).containsExactly(cenario);
        assertThat(new CondicaoTeste(null, tipo, "x", "x", "x", null).getAtiva()).isTrue();
        CondicaoTeste mesma = new CondicaoTeste(outroId, tipo, "x", "x", "x", true);
        CondicaoTeste outra = new CondicaoTeste(id, tipo, "x", "x", "x", true);
        assertThat(condicao).isEqualTo(mesma);
        assertThat(condicao).isNotEqualTo(outra);
        assertThat(condicao).isNotEqualTo("outro tipo");
        assertThat(condicao.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do cenário de teste")
    void deveAcessarDadosDoCenarioTeste() {
        // Arrange
        CondicaoTeste condicao = new CondicaoTeste();
        CenarioTeste cenario = new CenarioTeste(id, condicao, "Cenário", "entrada", true);

        // Act
        cenario.setId(outroId);
        cenario.setCondicaoTeste(condicao);
        cenario.setNome("Cenário atualizado");
        cenario.setEntradaSimulada("entrada atualizada");
        cenario.setFraudeEsperada(false);

        // Assert
        assertThat(cenario.getId()).isEqualTo(outroId);
        assertThat(cenario.getCondicaoTeste()).isSameAs(condicao);
        assertThat(cenario.getNome()).isEqualTo("Cenário atualizado");
        assertThat(cenario.getEntradaSimulada()).isEqualTo("entrada atualizada");
        assertThat(cenario.getFraudeEsperada()).isFalse();
        CenarioTeste mesmo = new CenarioTeste(outroId, condicao, "x", "x", false);
        CenarioTeste outro = new CenarioTeste(id, condicao, "x", "x", false);
        assertThat(cenario).isEqualTo(mesmo);
        assertThat(cenario).isNotEqualTo(outro);
        assertThat(cenario).isNotEqualTo("outro tipo");
        assertThat(cenario.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados da receita")
    void deveAcessarDadosDaReceita() {
        // Arrange
        Paciente paciente = new Paciente();
        Medico medico = new Medico();
        Receita receita = new Receita(
                id, "REC-1", "hash-1", LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDate.of(2026, 2, 1), "assinatura", null, null, paciente, medico
        );
        ReceitaItem item = new ReceitaItem();
        Fraude fraude = new Fraude();

        // Act
        receita.setId(outroId);
        receita.setCodigoReceita("REC-2");
        receita.setHashConteudo("hash-2");
        receita.setDataEmissao(LocalDateTime.of(2026, 2, 1, 10, 0));
        receita.setDataValidade(LocalDate.of(2026, 3, 1));
        receita.setAssinaturaDigital("nova assinatura");
        receita.setAssinaturaValida(true);
        receita.setValidadeOk(false);
        receita.setSituacaoAnalise(2);
        receita.setPaciente(paciente);
        receita.setMedico(medico);
        receita.setItens(new ArrayList<>(List.of(item)));
        receita.setFraudes(new ArrayList<>(List.of(fraude)));

        // Assert
        assertThat(receita.getId()).isEqualTo(outroId);
        assertThat(receita.getCodigoReceita()).isEqualTo("REC-2");
        assertThat(receita.getHashConteudo()).isEqualTo("hash-2");
        assertThat(receita.getDataEmissao()).isEqualTo(LocalDateTime.of(2026, 2, 1, 10, 0));
        assertThat(receita.getDataValidade()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(receita.getAssinaturaDigital()).isEqualTo("nova assinatura");
        assertThat(receita.getAssinaturaValida()).isTrue();
        assertThat(receita.getValidadeOk()).isFalse();
        assertThat(receita.getSituacaoAnalise()).isEqualTo(2);
        assertThat(receita.getPaciente()).isSameAs(paciente);
        assertThat(receita.getMedico()).isSameAs(medico);
        assertThat(receita.getItens()).containsExactly(item);
        assertThat(receita.getFraudes()).containsExactly(fraude);
        assertThat(new Receita().getSituacaoAnalise()).isEqualTo(1);
        assertThat(new Receita(id, "x", "x", null, null, null, null, null, paciente, medico)
                .getAssinaturaValida()).isFalse();
        assertThat(new Receita(id, "x", "x", null, null, null, null, null, paciente, medico)
                .getValidadeOk()).isTrue();
        assertThat(receita).isEqualTo(new Receita(outroId, "x", "x", null, null, null, true, true, paciente, medico));
        assertThat(receita).isNotEqualTo(new Receita(id, "x", "x", null, null, null, true, true, paciente, medico));
        assertThat(receita).isNotEqualTo("outro tipo");
        assertThat(receita.hashCode()).isEqualTo(outroId.hashCode());

        // Act & Assert
        Receita receitaComItens = new Receita();
        receitaComItens.adicionarItem(item);
        assertThat(item.getReceita()).isSameAs(receitaComItens);
        receitaComItens.adicionarFraude(fraude);
        assertThat(fraude.getReceita()).isSameAs(receitaComItens);
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do item da receita")
    void deveAcessarDadosDoItemDaReceita() {
        // Arrange
        Receita receita = new Receita();
        Medicamento medicamento = new Medicamento();
        ReceitaItem item = new ReceitaItem(id, receita, medicamento, BigDecimal.ONE, 1, "posologia");

        // Act
        item.setId(outroId);
        item.setReceita(receita);
        item.setMedicamento(medicamento);
        item.setDosagemPrescrita(new BigDecimal("2.50"));
        item.setQuantidade(3);
        item.setPosologia("duas vezes ao dia");

        // Assert
        assertThat(item.getId()).isEqualTo(outroId);
        assertThat(item.getReceita()).isSameAs(receita);
        assertThat(item.getMedicamento()).isSameAs(medicamento);
        assertThat(item.getDosagemPrescrita()).isEqualByComparingTo("2.50");
        assertThat(item.getQuantidade()).isEqualTo(3);
        assertThat(item.getPosologia()).isEqualTo("duas vezes ao dia");
        ReceitaItem mesmo = new ReceitaItem(outroId, receita, medicamento, BigDecimal.ONE, 1, "x");
        ReceitaItem outro = new ReceitaItem(id, receita, medicamento, BigDecimal.ONE, 1, "x");
        assertThat(item).isEqualTo(mesmo);
        assertThat(item).isNotEqualTo(outro);
        assertThat(item).isNotEqualTo("outro tipo");
        assertThat(item.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados da fraude")
    void deveAcessarDadosDaFraude() {
        // Arrange
        Receita receita = new Receita();
        TipoFraude tipo = new TipoFraude();
        LocalDateTime deteccao = LocalDateTime.of(2026, 1, 1, 10, 0);
        Fraude fraude = new Fraude(id, receita, tipo, deteccao, "evidência", null);

        // Act
        fraude.setId(outroId);
        fraude.setReceita(receita);
        fraude.setTipoFraude(tipo);
        fraude.setDataDeteccao(deteccao.plusDays(1));
        fraude.setDetalhesEvidencia("evidência atualizada");
        fraude.setResolvida(true);

        // Assert
        assertThat(fraude.getId()).isEqualTo(outroId);
        assertThat(fraude.getReceita()).isSameAs(receita);
        assertThat(fraude.getTipoFraude()).isSameAs(tipo);
        assertThat(fraude.getDataDeteccao()).isEqualTo(deteccao.plusDays(1));
        assertThat(fraude.getDetalhesEvidencia()).isEqualTo("evidência atualizada");
        assertThat(fraude.getResolvida()).isTrue();
        Fraude padrao = new Fraude(null, receita, tipo, null, null, null);
        assertThat(padrao.getDataDeteccao()).isNotNull();
        assertThat(padrao.getResolvida()).isFalse();
        Fraude mesma = new Fraude(outroId, receita, tipo, deteccao, "x", false);
        Fraude outra = new Fraude(id, receita, tipo, deteccao, "x", false);
        assertThat(fraude).isEqualTo(mesma);
        assertThat(fraude).isNotEqualTo(outra);
        assertThat(fraude).isNotEqualTo("outro tipo");
        assertThat(fraude.hashCode()).isEqualTo(outroId.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do talão ativo")
    void deveAcessarDadosDoTalaoAtivo() {
        // Arrange
        TalaoAtivo talao = new TalaoAtivo();
        UnidadeGestora unidade = new UnidadeGestora();
        AppUser usuario = new AppUser();
        LocalDateTime agora = LocalDateTime.of(2026, 1, 1, 10, 0);

        // Act
        talao.setId(id);
        talao.setUnidadeGestora(unidade);
        talao.setSerie("A");
        talao.setNumeracaoInicial(10);
        talao.setNumeracaoFinal(20);
        talao.setObservacao("observação");
        talao.setUsuarioCadastro(usuario);
        talao.setUsuarioAlteracao(usuario);
        talao.setDataCriacao(agora);
        talao.setDataAlteracao(agora.plusDays(1));

        // Assert
        assertThat(talao.getId()).isEqualTo(id);
        assertThat(talao.getUnidadeGestora()).isSameAs(unidade);
        assertThat(talao.getSerie()).isEqualTo("A");
        assertThat(talao.getNumeracaoInicial()).isEqualTo(10);
        assertThat(talao.getNumeracaoFinal()).isEqualTo(20);
        assertThat(talao.getObservacao()).isEqualTo("observação");
        assertThat(talao.getUsuarioCadastro()).isSameAs(usuario);
        assertThat(talao.getUsuarioAlteracao()).isSameAs(usuario);
        assertThat(talao.getDataCriacao()).isEqualTo(agora);
        assertThat(talao.getDataAlteracao()).isEqualTo(agora.plusDays(1));
        TalaoAtivo mesmo = new TalaoAtivo();
        mesmo.setId(id);
        TalaoAtivo outro = new TalaoAtivo();
        outro.setId(outroId);
        assertThat(talao).isEqualTo(mesmo);
        assertThat(talao).isNotEqualTo(outro);
        assertThat(talao).isNotEqualTo("outro tipo");
        assertThat(talao.hashCode()).isEqualTo(id.hashCode());
    }

    @Test
    @DisplayName("Deve acessar e atualizar os dados do talão suspenso")
    void deveAcessarDadosDoTalaoSuspenso() {
        // Arrange
        TalaoSuspenso talao = new TalaoSuspenso();
        UnidadeGestora unidade = new UnidadeGestora();
        AppUser usuario = new AppUser();
        LocalDateTime agora = LocalDateTime.of(2026, 1, 1, 10, 0);

        // Act
        talao.setId(id);
        talao.setUnidadeGestora(unidade);
        talao.setSerie("B");
        talao.setNumeracaoInicial(30);
        talao.setNumeracaoFinal(40);
        talao.setObservacao("observação suspensa");
        talao.setUsuarioCadastro(usuario);
        talao.setUsuarioAlteracao(usuario);
        talao.setDataCriacao(agora);
        talao.setDataAlteracao(agora.plusDays(1));

        // Assert
        assertThat(talao.getId()).isEqualTo(id);
        assertThat(talao.getUnidadeGestora()).isSameAs(unidade);
        assertThat(talao.getSerie()).isEqualTo("B");
        assertThat(talao.getNumeracaoInicial()).isEqualTo(30);
        assertThat(talao.getNumeracaoFinal()).isEqualTo(40);
        assertThat(talao.getObservacao()).isEqualTo("observação suspensa");
        assertThat(talao.getUsuarioCadastro()).isSameAs(usuario);
        assertThat(talao.getUsuarioAlteracao()).isSameAs(usuario);
        assertThat(talao.getDataCriacao()).isEqualTo(agora);
        assertThat(talao.getDataAlteracao()).isEqualTo(agora.plusDays(1));
        TalaoSuspenso mesmo = new TalaoSuspenso();
        mesmo.setId(id);
        TalaoSuspenso outro = new TalaoSuspenso();
        outro.setId(outroId);
        assertThat(talao).isEqualTo(mesmo);
        assertThat(talao).isNotEqualTo(outro);
        assertThat(talao).isNotEqualTo("outro tipo");
        assertThat(talao.hashCode()).isEqualTo(id.hashCode());
    }
}
