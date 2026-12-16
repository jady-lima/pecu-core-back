package com.pecucore.system.core.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class AgroCorePropertiesTest {

    private final ApplicationContextRunner contexto = new ApplicationContextRunner()
            .withUserConfiguration(AgroCoreConfig.class);

    @Test
    void deveLerAAplicacaoAtiva() {
        contexto.withPropertyValues("agrocore.aplicacao= Bovinos ")
                .run(ctx -> assertThat(ctx.getBean(AgroCoreProperties.class).aplicacao())
                        .isEqualTo("bovinos"));
    }

    @Test
    void naoDeveSubirComAplicacaoEmBranco() {
        contexto.withPropertyValues("agrocore.aplicacao= ")
                .run(ctx -> assertThat(ctx).hasFailed());
    }

    @Test
    void naoDeveSubirSemAplicacaoConfigurada() {
        contexto.run(ctx -> assertThat(ctx).hasFailed());
    }
}