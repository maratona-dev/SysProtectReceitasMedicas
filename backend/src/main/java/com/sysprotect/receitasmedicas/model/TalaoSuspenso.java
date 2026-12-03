package com.sysprotect.receitasmedicas.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "talao_suspenso")
public class TalaoSuspenso {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unidade_gestora_id", nullable = false)
    private UnidadeGestora unidadeGestora;

    @Column(name = "serie", nullable = false, length = 20)
    private String serie;

    @Column(name = "numeracao_inicial", nullable = false)
    private Integer numeracaoInicial;

    @Column(name = "numeracao_final", nullable = false)
    private Integer numeracaoFinal;

    @Column(name = "observacao", length = 500)
    private String observacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_cadastro_id", nullable = false)
    private AppUser usuarioCadastro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_alteracao_id")
    private AppUser usuarioAlteracao;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_alteracao")
    private LocalDateTime dataAlteracao;

    public TalaoSuspenso() {
    }

    @PrePersist
    protected void prePersist() {
        if (this.dataCriacao == null) {
            this.dataCriacao = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void preUpdate() {
        this.dataAlteracao = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UnidadeGestora getUnidadeGestora() {
        return unidadeGestora;
    }

    public void setUnidadeGestora(UnidadeGestora unidadeGestora) {
        this.unidadeGestora = unidadeGestora;
    }

    public String getSerie() {
        return serie;
    }

    public void setSerie(String serie) {
        this.serie = serie;
    }

    public Integer getNumeracaoInicial() {
        return numeracaoInicial;
    }

    public void setNumeracaoInicial(Integer numeracaoInicial) {
        this.numeracaoInicial = numeracaoInicial;
    }

    public Integer getNumeracaoFinal() {
        return numeracaoFinal;
    }

    public void setNumeracaoFinal(Integer numeracaoFinal) {
        this.numeracaoFinal = numeracaoFinal;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public AppUser getUsuarioCadastro() {
        return usuarioCadastro;
    }

    public void setUsuarioCadastro(AppUser usuarioCadastro) {
        this.usuarioCadastro = usuarioCadastro;
    }

    public AppUser getUsuarioAlteracao() {
        return usuarioAlteracao;
    }

    public void setUsuarioAlteracao(AppUser usuarioAlteracao) {
        this.usuarioAlteracao = usuarioAlteracao;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataAlteracao() {
        return dataAlteracao;
    }

    public void setDataAlteracao(LocalDateTime dataAlteracao) {
        this.dataAlteracao = dataAlteracao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof TalaoSuspenso talao)) {
            return false;
        }

        return Objects.equals(id, talao.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
