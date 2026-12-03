package com.sysprotect.receitasmedicas.service;

public interface OcrReceitaClient {
    String extrairTexto(byte[] imagem, String nomeArquivo, String contentType);
}
