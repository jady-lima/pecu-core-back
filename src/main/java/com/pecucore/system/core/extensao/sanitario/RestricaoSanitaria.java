package com.pecucore.system.core.extensao.sanitario;

import com.pecucore.system.core.model.StatusAnimal;

public record RestricaoSanitaria(StatusAnimal statusBloqueado, String motivo) {

    public RestricaoSanitaria {
        if (statusBloqueado == null || motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("A restrição sanitária precisa do status bloqueado e do motivo.");
        }
    }
}
