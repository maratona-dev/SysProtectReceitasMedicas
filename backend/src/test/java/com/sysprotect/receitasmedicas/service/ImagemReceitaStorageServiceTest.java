package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sysprotect.receitasmedicas.config.MinioProperties;
import com.sysprotect.receitasmedicas.exception.ArmazenamentoException;
import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.RemoveObjectArgs;
import java.io.ByteArrayInputStream;
import okhttp3.Headers;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ImagemReceitaStorageService")
class ImagemReceitaStorageServiceTest {

    @Mock
    private MinioClient minioClient;

    private MinioProperties properties;
    private ImagemReceitaStorageService service;

    @BeforeEach
    void configurar() {
        properties = new MinioProperties();
        service = new ImagemReceitaStorageService(minioClient, properties);
    }

    @Test
    @DisplayName("Armazena imagem válida no bucket existente")
    void armazenaImagemValida() throws Exception {
        // Arrange
        byte[] imagem = {1, 2, 3};
        when(minioClient.bucketExists(any(BucketExistsArgs.class))).thenReturn(true);

        // Act
        String objectKey = service.armazenar(imagem, "image/jpeg");

        // Assert
        assertThat(objectKey).startsWith("receitas/").endsWith(".jpg");
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    @Test
    @DisplayName("Cria o bucket antes de armazenar a primeira imagem")
    void criaBucketQuandoAindaNaoExiste() throws Exception {
        // Arrange
        when(minioClient.bucketExists(any(BucketExistsArgs.class))).thenReturn(false);

        // Act
        service.armazenar(new byte[] {1}, "image/png");

        // Assert
        verify(minioClient).makeBucket(any());
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    @Test
    @DisplayName("Rejeita imagem vazia")
    void rejeitaImagemVazia() throws Exception {
        // Arrange
        byte[] imagemVazia = new byte[0];

        // Act & Assert
        assertThatThrownBy(() -> service.armazenar(imagemVazia, "image/png"))
                .isInstanceOf(IllegalArgumentException.class);
        verify(minioClient, never()).putObject(any(PutObjectArgs.class));
    }

    @Test
    @DisplayName("Rejeita formato que o serviço OCR não suporta")
    void rejeitaFormatoNaoSuportado() throws Exception {
        // Arrange
        byte[] imagem = {1};

        // Act & Assert
        assertThatThrownBy(() -> service.armazenar(imagem, "application/pdf"))
                .isInstanceOf(IllegalArgumentException.class);
        verify(minioClient, never()).putObject(any(PutObjectArgs.class));
    }

    @Test
    @DisplayName("Rejeita imagem acima do limite configurado")
    void rejeitaImagemAcimaDoLimite() throws Exception {
        // Arrange
        properties.setMaxFileSizeBytes(2);

        // Act & Assert
        assertThatThrownBy(() -> service.armazenar(new byte[] {1, 2, 3}, "image/png"))
                .isInstanceOf(IllegalArgumentException.class);
        verify(minioClient, never()).putObject(any(PutObjectArgs.class));
    }

    @Test
    @DisplayName("Traduz falha de armazenamento para exceção da aplicação")
    void traduzFalhaDoMinio() throws Exception {
        // Arrange
        when(minioClient.bucketExists(any(BucketExistsArgs.class)))
                .thenThrow(new IOException("MinIO indisponível"));

        // Act & Assert
        assertThatThrownBy(() -> service.armazenar(new byte[] {1}, "image/png"))
                .isInstanceOf(ArmazenamentoException.class)
                .hasMessageContaining("armazenar a imagem");
    }

    @Test
    @DisplayName("Lê os bytes armazenados no MinIO")
    void leImagemDoMinio() throws Exception {
        // Arrange
        when(minioClient.getObject(any(GetObjectArgs.class)))
                .thenReturn(new GetObjectResponse(new Headers.Builder().build(), "receitas-medicas", "", "receitas/imagem.png",
                        new ByteArrayInputStream(new byte[] {4, 5, 6})));

        // Act
        byte[] imagem = service.ler("receitas/imagem.png");

        // Assert
        assertThat(imagem).containsExactly(4, 5, 6);
    }

    @Test
    @DisplayName("Remove o objeto da imagem no MinIO")
    void removeImagemDoMinio() throws Exception {
        // Arrange
        String objectKey = "receitas/imagem.png";

        // Act
        service.remover(objectKey);

        // Assert
        verify(minioClient).removeObject(any(RemoveObjectArgs.class));
    }
}
