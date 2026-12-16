package com.pecucore.system.core.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Locale;

@Validated
@ConfigurationProperties(prefix = "agrocore")
public record AgroCoreProperties(@NotBlank String aplicacao) {

    public AgroCoreProperties {
        aplicacao = aplicacao != null ? aplicacao.trim().toLowerCase(Locale.ROOT) : null;
    }
}
