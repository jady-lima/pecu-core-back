package com.pecucore.system.core.extensao;

import java.util.List;

public class PontoFlexivelInvalidoException extends RuntimeException {

    private final String aplicacao;
    private final List<String> problemas;

    public PontoFlexivelInvalidoException(String aplicacao, List<String> problemas) {
        super("A aplicação " + aplicacao + " não atende aos pontos flexíveis do núcleo: " + problemas);
        this.aplicacao = aplicacao;
        this.problemas = List.copyOf(problemas);
    }

    public String getAplicacao() {
        return aplicacao;
    }

    public List<String> getProblemas() {
        return problemas;
    }
}
