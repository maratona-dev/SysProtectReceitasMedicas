package com.sysprotect.receitasmedicas.model;

import com.sysprotect.receitasmedicas.enums.StatusIaProcessamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ia_processamentos")
public class IaProcessamento {

    @Id
    @Column(name = "sguid", nullable = false, updatable = false)
    private UUID sguid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receita_id", nullable = false)
    private Receita receita;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusIaProcessamento status = StatusIaProcessamento.PENDENTE;

    @Column(name = "tentativas", nullable = false)
    private int tentativas;

    @Column(name = "resultado_json", columnDefinition = "TEXT")
    private String resultadoJson;

    @Column(name = "erro_processamento", columnDefinition = "TEXT")
    private String erroProcessamento;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected IaProcessamento() {
    }

    public IaProcessamento(UUID sguid, Receita receita) {
        this.sguid = sguid;
        this.receita = receita;
    }

    @PrePersist
    void aoPersistir() {
        LocalDateTime agora = LocalDateTime.now();
        criadoEm = agora;
        atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    public UUID getSguid() {
        return sguid;
    }

    public Receita getReceita() {
        return receita;
    }

    public StatusIaProcessamento getStatus() {
        return status;
    }

    public void setStatus(StatusIaProcessamento status) {
        this.status = status;
    }

    public int getTentativas() {
        return tentativas;
    }

    public void incrementarTentativas() {
        tentativas++;
    }

    public String getResultadoJson() {
        return resultadoJson;
    }

    public void setResultadoJson(String resultadoJson) {
        this.resultadoJson = resultadoJson;
    }

    public String getErroProcessamento() {
        return erroProcessamento;
    }

    public void setErroProcessamento(String erroProcessamento) {
        this.erroProcessamento = erroProcessamento;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
