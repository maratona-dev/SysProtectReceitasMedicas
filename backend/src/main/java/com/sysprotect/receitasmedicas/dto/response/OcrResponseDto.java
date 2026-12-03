package com.sysprotect.receitasmedicas.dto.response;

public record OcrResponseDto(String filename, String language, String text, int characters) {
}
