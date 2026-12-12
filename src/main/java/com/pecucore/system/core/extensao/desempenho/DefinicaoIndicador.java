package com.pecucore.system.core.extensao.desempenho;

public record DefinicaoIndicador(String nome, String unidade) {

    public DefinicaoIndicador {
        if (nome == null || nome.isBlank() || unidade == null || unidade.isBlank()) {
            throw new IllegalArgumentException("O indicador de desempenho precisa de nome e unidade.");
        }
    }
}
