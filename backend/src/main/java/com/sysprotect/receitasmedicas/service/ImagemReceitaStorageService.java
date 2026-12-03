package com.sysprotect.receitasmedicas.service;

import com.sysprotect.receitasmedicas.config.MinioProperties;
import com.sysprotect.receitasmedicas.exception.ArmazenamentoException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ImagemReceitaStorageService {

    private static final Map<String, String> EXTENSOES_POR_TIPO = Map.of(
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/tiff", "tiff",
            "image/bmp", "bmp");

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public ImagemReceitaStorageService(MinioClient minioClient, MinioProperties properties) {
        this.minioClient = minioClient;
        this.properties = properties;
    }

    public String armazenar(byte[] conteudo, String contentType) {
        validar(conteudo, contentType);
        String objectKey = "receitas/" + UUID.randomUUID() + "." + EXTENSOES_POR_TIPO.get(contentType);

        try {
            garantirBucket();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .stream(new ByteArrayInputStream(conteudo), conteudo.length, -1)
                    .contentType(contentType)
                    .build());
            return objectKey;
        } catch (Exception exception) {
            throw new ArmazenamentoException("Não foi possível armazenar a imagem da receita.", exception);
        }
    }

    public void remover(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return;
        }
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
        } catch (Exception exception) {
            throw new ArmazenamentoException("Não foi possível remover a imagem da receita.", exception);
        }
    }

    public byte[] ler(String objectKey) {
        try (var object = minioClient.getObject(GetObjectArgs.builder()
                .bucket(properties.getBucket())
                .object(objectKey)
                .build())) {
            return object.readAllBytes();
        } catch (Exception exception) {
            throw new ArmazenamentoException("Não foi possível ler a imagem da receita.", exception);
        }
    }

    private void validar(byte[] conteudo, String contentType) {
        if (conteudo == null || conteudo.length == 0) {
            throw new IllegalArgumentException("A imagem da receita é obrigatória.");
        }
        if (conteudo.length > properties.getMaxFileSizeBytes()) {
            throw new IllegalArgumentException("A imagem da receita excede o limite permitido.");
        }
        if (!EXTENSOES_POR_TIPO.containsKey(contentType)) {
            throw new IllegalArgumentException("Formato de imagem não suportado.");
        }
    }

    private void garantirBucket() throws IOException, NoSuchAlgorithmException, InvalidKeyException,
            io.minio.errors.MinioException {
        boolean existe = minioClient.bucketExists(BucketExistsArgs.builder()
                .bucket(properties.getBucket())
                .build());
        if (!existe) {
            minioClient.makeBucket(MakeBucketArgs.builder()
                    .bucket(properties.getBucket())
                    .build());
        }
    }
}
