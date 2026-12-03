package com.sysprotect.receitasmedicas.service;

import java.util.Objects;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.CreateModelInteraction;
import com.google.genai.gaos.models.interactions.Interaction;
import com.google.genai.gaos.models.interactions.InteractionsInput;
import com.google.genai.gaos.models.interactions.Model;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import com.sysprotect.receitasmedicas.config.GoogleGenAiProperties;

public class GoogleGenAiAnalysisService implements GenAiAnalysisService {

    private static final String INSTRUCAO_SISTEMA =
            "Você auxilia na leitura de receitas médicas. "
            + "Analise somente o texto OCR fornecido. Não invente dados nem conclua diagnóstico clínico. "
            + "Retorne um JSON conciso em português com os campos: dados_identificados, inconsistencias, "
            + "confianca_leitura e observacao. Indique campos ilegíveis como null e trate o resultado como apoio à revisão humana.";

    private static final String PROMPT_PREFIX =
            "Leia esta transcrição de receita médica e devolva a análise solicitada:\n\n";

    private final GoogleGenAiInteractionClient interactionClient;
    private final GoogleGenAiProperties properties;

    public GoogleGenAiAnalysisService(
            Client client,
            GoogleGenAiProperties properties) {

        this(
                request -> Objects.requireNonNull(client, "Google GenAI Client não pode ser nulo.")
                        .interactions
                        .create(request)
                        .interaction(),
                properties
        );
    }

    GoogleGenAiAnalysisService(
            GoogleGenAiInteractionClient interactionClient,
            GoogleGenAiProperties properties) {

        this.interactionClient = Objects.requireNonNull(
                interactionClient,
                "Google GenAI Interaction Client não pode ser nulo."
        );

        this.properties = Objects.requireNonNull(
                properties,
                "Google GenAI Properties não pode ser nulo."
        );
    }

    @Override
    public String analisarTextoReceita(String textoOcr) {

        if (textoOcr == null || textoOcr.isBlank()) {
            throw new IllegalArgumentException(
                    "O texto OCR da receita não pode estar vazio."
            );
        }

        if (properties.getModel() == null || properties.getModel().isBlank()) {
            throw new IllegalStateException(
                    "O modelo Google GenAI não foi configurado."
            );
        }

        CreateModelInteraction interactionParams =
                CreateModelInteraction.builder()
                        .model(Model.of(properties.getModel()))
                        .systemInstruction(INSTRUCAO_SISTEMA)
                        .input(InteractionsInput.of(PROMPT_PREFIX + textoOcr))
                        .store(false)
                        .build();

        CreateInteractionRequestBody request =
                CreateInteractionRequestBody.of(interactionParams);

        Interaction interaction = interactionClient.create(request)
                .orElseThrow(() -> new IllegalStateException(
                        "Gemini não retornou uma interação."
                ));

        return interaction.outputText()
                .filter(text -> !text.isBlank())
                .orElseThrow(() -> new IllegalStateException(
                        "Gemini não retornou texto para a receita."
                ));
    }
}