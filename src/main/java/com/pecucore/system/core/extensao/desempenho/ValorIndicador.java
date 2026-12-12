package com.pecucore.system.core.extensao.desempenho;

public record ValorIndicador(double valor, long diasAvaliados) {

    public ValorIndicador {
        if (!Double.isFinite(valor)) {
            throw new IllegalArgumentException("O valor do indicador precisa ser um número finito.");
        }
        if (diasAvaliados <= 0) {
            throw new IllegalArgumentException("O valor do indicador precisa de pelo menos um dia avaliado.");
        }
    }
}
