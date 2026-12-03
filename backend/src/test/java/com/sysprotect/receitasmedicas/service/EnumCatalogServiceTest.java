package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EnumCatalogServiceTest {

    private final EnumCatalogService service = new EnumCatalogService();

    @Test
    void returnsStableCodesWithHumanReadableDescriptions() {
        var catalog = service.listar();

        assertThat(catalog.categoriasFraude())
                .anySatisfy(option -> {
                    assertThat(option.codigo()).isEqualTo("MEDICO_INVALIDO");
                    assertThat(option.descricao()).isEqualTo("Médico Inválido");
                    assertThat(option.valor()).isEqualTo(1);
                });
        assertThat(catalog.statusProcessamentoReceita())
                .anySatisfy(option -> {
                    assertThat(option.codigo()).isEqualTo("OCR_EM_ANDAMENTO");
                    assertThat(option.descricao()).isEqualTo("Leitura da imagem em andamento");
                });
    }
}
