package com.sysprotect.receitasmedicas.service;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.CreateModelInteraction;
import com.google.genai.gaos.models.interactions.Interaction;
import com.google.genai.gaos.models.interactions.InteractionsInput;
import com.google.genai.gaos.models.interactions.Model;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import com.sysprotect.receitasmedicas.config.GoogleGenAiProperties;

public class GoogleGenAiAnalysisService implements GenAiAnalysisService {

    private static final String INSTRUCAO_SISTEMA = "Você auxilia na leitura de receitas médicas. "
            + "Analise somente o texto OCR fornecido. Não invente dados nem conclua diagnóstico clínico. "
            + "Retorne um JSON conciso em português com os campos: dados_identificados, inconsistencias, "
            + "confianca_leitura e observacao. Indique campos ilegíveis como null e trate o resultado como apoio à revisão humana.";

    private final Client client;
    private final GoogleGenAiProperties properties;

    public GoogleGenAiAnalysisService(Client client, GoogleGenAiProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    @Override
    public String analisarTextoReceita(String textoOcr) {
        if (textoOcr == null || textoOcr.isBlank()) {
            throw new IllegalArgumentException("O texto OCR da receita não pode estar vazio.");
        }

        CreateModelInteraction interactionParams = CreateModelInteraction.builder()
                .model(Model.of(properties.getModel()))
                .systemInstruction(INSTRUCAO_SISTEMA)
                .input(InteractionsInput.of("Leia esta transcrição de receita médica e devolva a análise solicitada:\n\n"
                        + textoOcr))
                .store(false)
                .build();

        Interaction interaction = client.interactions
                .create(CreateInteractionRequestBody.of(interactionParams))
                .interaction()
                .orElseThrow(() -> new IllegalStateException("Gemini não retornou uma interação."));

        return interaction.outputText()
                .filter(text -> !text.isBlank())
                .orElseThrow(() -> new IllegalStateException("Gemini não retornou texto para a receita."));
    }
}
