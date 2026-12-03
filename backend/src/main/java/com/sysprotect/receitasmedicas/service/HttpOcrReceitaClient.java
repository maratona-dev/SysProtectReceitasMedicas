package com.sysprotect.receitasmedicas.service;

import com.sysprotect.receitasmedicas.dto.response.OcrResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class HttpOcrReceitaClient implements OcrReceitaClient {

    private final RestClient restClient;

    public HttpOcrReceitaClient(RestClient.Builder builder, @Value("${ocr.url:http://localhost:8000}") String ocrUrl) {
        this.restClient = builder.baseUrl(ocrUrl).build();
    }

    @Override
    public String extrairTexto(byte[] imagem, String nomeArquivo, String contentType) {
        ByteArrayResource resource = new ByteArrayResource(imagem) {
            @Override
            public String getFilename() {
                return nomeArquivo == null || nomeArquivo.isBlank() ? "receita" : nomeArquivo;
            }
        };
        HttpHeaders arquivoHeaders = new HttpHeaders();
        arquivoHeaders.setContentType(MediaType.parseMediaType(contentType));
        MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
        parts.add("file", new HttpEntity<>(resource, arquivoHeaders));

        OcrResponseDto resposta = restClient.post()
                .uri("/api/ocr/extract")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(parts)
                .retrieve()
                .body(OcrResponseDto.class);
        if (resposta == null) {
            throw new IllegalStateException("O serviço OCR retornou resposta vazia.");
        }
        return resposta.text();
    }
}
