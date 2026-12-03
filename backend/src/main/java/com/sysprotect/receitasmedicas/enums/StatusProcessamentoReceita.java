package com.sysprotect.receitasmedicas.enums;

public enum StatusProcessamentoReceita {
    PENDENTE("Aguardando processamento"),
    OCR_EM_ANDAMENTO("Leitura da imagem em andamento"),
    IA_EM_ANDAMENTO("Análise por inteligência artificial em andamento"),
    CONCLUIDO("Processamento concluído"),
    ERRO("Falha no processamento");

    private final String nome;

    StatusProcessamentoReceita(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
