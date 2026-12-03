package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@DisplayName("Testes do HttpOcrReceitaClient")
class HttpOcrReceitaClientTest {

    @Test
    @DisplayName("Envia a imagem ao serviço OCR e devolve o texto extraído")
    void enviaImagemERecebeTexto() {
        // Arrange
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://ocr.local/api/ocr/extract"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.MULTIPART_FORM_DATA))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"file\"")))
                .andRespond(withSuccess(
                        "{\"filename\":\"receita.png\",\"language\":\"por+eng\",\"text\":\"Nome: Ana\",\"characters\":9}",
                        MediaType.APPLICATION_JSON));
        HttpOcrReceitaClient client = new HttpOcrReceitaClient(builder, "http://ocr.local");

        // Act
        String texto = client.extrairTexto(new byte[] {1, 2, 3}, "receita.png", "image/png");

        // Assert
        assertThat(texto).isEqualTo("Nome: Ana");
        server.verify();
    }
}
