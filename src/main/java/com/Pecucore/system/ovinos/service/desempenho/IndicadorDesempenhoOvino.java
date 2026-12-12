package com.Pecucore.system.ovinos.service.desempenho;


import com.pecucore.system.core.extensao.desempenho.EscalaCondicaoCorporal;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.DefinicaoIndicador;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.extensao.desempenho.PontuacaoRanking;
import com.pecucore.system.core.model.Pesagem;
import com.pecucore.system.core.service.calculo.CalculadoraVariacaoPeso;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class IndicadorDesempenhoOvino implements IndicadorDesempenho {

    private static final DefinicaoIndicador DEFINICAO= new com.pecucore.system.core.extensao.desempenho.DefinicaoIndicador("gmd", "kg/dia");
    private static final EscalaCondicaoCorporal ESCALA_ECC = new EscalaCondicaoCorporal(1, 5, 0.5);


    @Autowired
    private CalculadoraVariacaoPeso calculadoraVariacaoPeso;

     @Override
     public String getDefinicao() {
        return DEFINICAO;
    }


        @Override
        public EscalaCondicaoCorporal getEscalaCondicaoCorporal() {
            return ESCALA_ECC;
        }

        @Override
        public Double calcular(Pesagem pesagemAnterior, double pesoAtualKg, LocalDate dataAtual) {
            return calculadoraVariacaoPeso.calcularPorDia(pesagemAnterior, pesoAtualKg, dataAtual);
            }

        @Override
        public Double calcularHistorico(Pesagem primeiraPesagem, Pesagem ultimaPesagem) {
            return calculadoraVariacaoPeso.calcularPorDia(primeiraPesagem, ultimaPesagem);
        }

    @Override
    public double calcularPontuacaoRanking(double valor, Meta meta) {return new PontuacaoRanking(valor); }

}
