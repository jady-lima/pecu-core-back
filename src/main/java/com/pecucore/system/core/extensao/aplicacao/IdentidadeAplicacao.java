package com.pecucore.system.core.extensao.aplicacao;

public record IdentidadeAplicacao(String nomeSistema, String especie, String nomeIdentificador) {

    public IdentidadeAplicacao {
        if (estaVazio(nomeSistema) || estaVazio(especie) || estaVazio(nomeIdentificador)) {
            throw new IllegalArgumentException("A identidade da aplicação precisa de nome do sistema, espécie e nome do identificador.");
        }
    }

    private static boolean estaVazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
