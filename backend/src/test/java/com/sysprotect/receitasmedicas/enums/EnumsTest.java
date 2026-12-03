package com.sysprotect.receitasmedicas.enums;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.sysprotect.receitasmedicas.exception.BusinessException;

@DisplayName("Testes dos enums e exceções")
class EnumsTest {

    @Test
    @DisplayName("Deve consultar categoria de fraude por código")
    void deveConsultarCategoriaFraudePorCodigo() {
        // Arrange
        int codigo = CategoriaFraude.RECEITA_VENCIDA.getCodigo();

        // Act
        CategoriaFraude categoria = CategoriaFraude.obterPorCodigo(codigo);
        String nome = CategoriaFraude.obterNomePorCodigo(codigo);

        // Assert
        assertThat(categoria).isEqualTo(CategoriaFraude.RECEITA_VENCIDA);
        assertThat(nome).isEqualTo(CategoriaFraude.RECEITA_VENCIDA.getNome());
        assertThat(CategoriaFraude.obterNomePorCodigo(-1)).isNull();
    }

    @Test
    @DisplayName("Deve rejeitar código de categoria de fraude inválido")
    void deveRejeitarCodigoDeCategoriaFraudeInvalido() {
        // Arrange
        int codigoInvalido = -1;

        // Act & Assert
        assertThatThrownBy(() -> CategoriaFraude.obterPorCodigo(codigoInvalido))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(String.valueOf(codigoInvalido));
    }

    @Test
    @DisplayName("Deve consultar situação da análise por código")
    void deveConsultarSituacaoAnalisePorCodigo() {
        // Arrange
        int codigo = SituacaoAnalise.SUSPEITA.getCodigo();

        // Act
        SituacaoAnalise situacao = SituacaoAnalise.obterPorCodigo(codigo);
        String nome = SituacaoAnalise.obterNomePorCodigo(codigo);

        // Assert
        assertThat(situacao).isEqualTo(SituacaoAnalise.SUSPEITA);
        assertThat(nome).isEqualTo("Suspeita");
        assertThat(SituacaoAnalise.obterNomePorCodigo(-1)).isNull();
    }

    @Test
    @DisplayName("Deve rejeitar código de situação inválido")
    void deveRejeitarCodigoDeSituacaoInvalido() {
        // Arrange
        int codigoInvalido = -1;

        // Act & Assert
        assertThatThrownBy(() -> SituacaoAnalise.obterPorCodigo(codigoInvalido))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(String.valueOf(codigoInvalido));
    }

    @Test
    @DisplayName("Deve consultar nome do tipo de receita por código")
    void deveConsultarTipoReceitaPorCodigo() {
        // Arrange
        int codigo = TipoReceitaEnum.RECEITA_AZUL.getCodigo();

        // Act
        String nome = TipoReceitaEnum.obterNomePorCodigo(codigo);

        // Assert
        assertThat(nome).isEqualTo("Receita Azul");
        assertThat(TipoReceitaEnum.obterNomePorCodigo(-1)).isNull();
    }

    @Test
    @DisplayName("Deve preservar mensagem de BusinessException")
    void devePreservarMensagemDeBusinessException() {
        // Arrange
        String mensagem = "Operação inválida";

        // Act
        BusinessException exception = new BusinessException(mensagem);

        // Assert
        assertThat(exception).hasMessage(mensagem);
    }
}
