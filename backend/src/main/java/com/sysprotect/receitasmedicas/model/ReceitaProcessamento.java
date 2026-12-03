package com.sysprotect.receitasmedicas.model;

import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "receita_processamentos")
public class ReceitaProcessamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receita_id", nullable = false, unique = true)
    private Receita receita;

    @Column(name = "imagem_object_key", nullable = false, unique = true, length = 512)
    private String imagemObjectKey;

    @Column(name = "imagem_nome_original", length = 255)
    private String imagemNomeOriginal;

    @Column(name = "imagem_content_type", nullable = false, length = 100)
    private String imagemContentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusProcessamentoReceita status = StatusProcessamentoReceita.PENDENTE;

    @Column(name = "texto_ocr", columnDefinition = "TEXT")
    private String textoOcr;

    @Column(name = "resultado_gemini", columnDefinition = "TEXT")
    private String resultadoGemini;

    @Column(name = "tentativas", nullable = false)
    private int tentativas;

    @Column(name = "erro_processamento", columnDefinition = "TEXT")
    private String erroProcessamento;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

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

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Receita getReceita() { return receita; }
    public void setReceita(Receita receita) { this.receita = receita; }
    public String getImagemObjectKey() { return imagemObjectKey; }
    public void setImagemObjectKey(String imagemObjectKey) { this.imagemObjectKey = imagemObjectKey; }
    public String getImagemNomeOriginal() { return imagemNomeOriginal; }
    public void setImagemNomeOriginal(String imagemNomeOriginal) { this.imagemNomeOriginal = imagemNomeOriginal; }
    public String getImagemContentType() { return imagemContentType; }
    public void setImagemContentType(String imagemContentType) { this.imagemContentType = imagemContentType; }
    public StatusProcessamentoReceita getStatus() { return status; }
    public void setStatus(StatusProcessamentoReceita status) { this.status = status; }
    public String getTextoOcr() { return textoOcr; }
    public void setTextoOcr(String textoOcr) { this.textoOcr = textoOcr; }
    public String getResultadoGemini() { return resultadoGemini; }
    public void setResultadoGemini(String resultadoGemini) { this.resultadoGemini = resultadoGemini; }
    public int getTentativas() { return tentativas; }
    public void setTentativas(int tentativas) { this.tentativas = tentativas; }
    public String getErroProcessamento() { return erroProcessamento; }
    public void setErroProcessamento(String erroProcessamento) { this.erroProcessamento = erroProcessamento; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
