package com.sysprotect.receitasmedicas.service;

import java.util.Optional;

import com.google.genai.gaos.models.interactions.Interaction;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;

@FunctionalInterface
public interface GoogleGenAiInteractionClient {

    Optional<Interaction> create(CreateInteractionRequestBody request);
}