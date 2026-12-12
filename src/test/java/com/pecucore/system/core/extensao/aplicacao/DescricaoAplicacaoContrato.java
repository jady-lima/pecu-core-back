package com.pecucore.system.core.extensao.aplicacao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contrato do ponto flexível DescricaoAplicacao.
 * Uso no núcleo: OpenAPIConfig (descrição do Swagger) e PromptAnaliseBuilder ({SISTEMA} e {ESPECIE} no prompt da IA).
 */
public abstract class DescricaoAplicacaoContrato {

    protected DescricaoAplicacao descricao;

    protected abstract DescricaoAplicacao criarDescricao();

    @BeforeEach
    public void prepararDescricao() {
        descricao = criarDescricao();
    }

    @Test
    @DisplayName("Identidade da aplicação informada (mensagens, Swagger e análise de IA)")
    public void identidadeInformada() {
        assertNotNull(descricao.getIdentidade());
    }
}
