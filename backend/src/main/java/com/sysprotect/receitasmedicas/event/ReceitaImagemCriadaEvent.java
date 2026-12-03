package com.sysprotect.receitasmedicas.event;

import java.util.UUID;

public record ReceitaImagemCriadaEvent(UUID receitaId, String imagemObjectKey) {
}
