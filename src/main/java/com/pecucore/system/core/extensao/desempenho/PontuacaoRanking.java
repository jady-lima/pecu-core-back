package com.pecucore.system.core.extensao.desempenho;

public record PontuacaoRanking(double valor) implements Comparable<PontuacaoRanking> {

    private static final PontuacaoRanking NEUTRA = new PontuacaoRanking(0.0);

    public PontuacaoRanking {
        if (!Double.isFinite(valor)) {
            throw new IllegalArgumentException("A pontuação do ranking precisa ser um número finito.");
        }
    }

    public static PontuacaoRanking neutra() {
        return NEUTRA;
    }

    @Override
    public int compareTo(PontuacaoRanking outra) {
        return Double.compare(valor, outra.valor);
    }
}
