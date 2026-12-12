package com.pecucore.system.equinos.service.desempenho;

import com.pecucore.system.core.extensao.desempenho.DefinicaoIndicador;
import com.pecucore.system.core.extensao.desempenho.EscalaCondicaoCorporal;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.extensao.desempenho.PontuacaoRanking;
import com.pecucore.system.core.extensao.desempenho.ValorIndicador;
import com.pecucore.system.core.model.Pesagem;
import com.pecucore.system.core.service.calculo.CalculadoraVariacaoPeso;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
public class IndicadorDesempenhoEquinos implements IndicadorDesempenho {

    private static final DefinicaoIndicador DEFINICAO = new DefinicaoIndicador("Variação de peso", "kg/dia");
    private static final EscalaCondicaoCorporal ESCALA_ECC = new EscalaCondicaoCorporal(1, 9, 0.5);

    @Autowired
    private CalculadoraVariacaoPeso calculadoraVariacaoPeso;

    @Override
    public DefinicaoIndicador getDefinicao() {
        return DEFINICAO;
    }

    @Override
    public EscalaCondicaoCorporal getEscalaCondicaoCorporal() {
        return ESCALA_ECC;
    }

    @Override
    public Optional<ValorIndicador> calcular(Pesagem pesagemAnterior, double pesoAtualKg, LocalDate dataAtual) {
        return calculadoraVariacaoPeso.calcularPorDia(pesagemAnterior, pesoAtualKg, dataAtual);
    }

    @Override
    public Optional<ValorIndicador> calcularHistorico(Pesagem primeiraPesagem, Pesagem ultimaPesagem) {
        return calculadoraVariacaoPeso.calcularPorDia(primeiraPesagem, ultimaPesagem);
    }

    @Override
    public PontuacaoRanking calcularPontuacaoRanking(double valor, Meta meta) {
        if (meta == null) {
            return PontuacaoRanking.neutra();
        }

        return switch (meta.avaliar(valor)) {
            case ABAIXO -> new PontuacaoRanking(valor - meta.minimo());
            case ACIMA -> new PontuacaoRanking(meta.maximo() - valor);
            case DENTRO -> PontuacaoRanking.neutra();
        };
    }
}
