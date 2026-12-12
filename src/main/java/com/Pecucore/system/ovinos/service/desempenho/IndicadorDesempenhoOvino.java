package com.Pecucore.system.ovinos.service.desempenho;


import com.pecucore.system.core.extensao.desempenho.EscalaCondicaoCorporal;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.model.Pesagem;
import com.pecucore.system.core.service.calculo.CalculadoraVariacaoPeso;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class IndicadorDesempenhoOvino implements IndicadorDesempenho {

    private static final String NOME = "GMD";
    private static final String UNIDADE = "kg/dia";
    private static final EscalaCondicaoCorporal ESCALA_ECC = new EscalaCondicaoCorporal(1, 5, 0.5);


    @Autowired
    private CalculadoraVariacaoPeso calculadoraVariacaoPeso;

    @Override
    public String getNome() {
        return NOME;
    }

        @Override
        public String getUnidade() {
            return UNIDADE;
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
    public double calcularPontuacaoRanking(double valor, Meta meta) {return valor;}

}
