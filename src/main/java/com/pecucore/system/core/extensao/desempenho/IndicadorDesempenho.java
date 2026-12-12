package com.pecucore.system.core.extensao.desempenho;

import com.pecucore.system.core.extensao.PontoFlexivel;
import com.pecucore.system.core.model.Pesagem;

import java.time.LocalDate;
import java.util.Optional;

@PontoFlexivel
public interface IndicadorDesempenho {

    DefinicaoIndicador getDefinicao();

    Optional<ValorIndicador> calcular(Pesagem pesagemAnterior, double pesoAtualKg, LocalDate dataAtual);

    Optional<ValorIndicador> calcularHistorico(Pesagem primeiraPesagem, Pesagem ultimaPesagem);

    EscalaCondicaoCorporal getEscalaCondicaoCorporal();

    /**
     * Pontuação para ordenar os animais no ranking do lote: maior pontuação = melhor posição.
     * Cada aplicação decide o que é "melhor" (ex.: corte = maior ganho; manutenção = ficar na faixa).
     * A meta pode ser null quando o lote não tem meta.
     */
    PontuacaoRanking calcularPontuacaoRanking(double valor, Meta meta);
}
