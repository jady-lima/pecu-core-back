package com.pecucore.system.core.service.calculo;

import com.pecucore.system.core.extensao.desempenho.ValorIndicador;
import com.pecucore.system.core.model.Pesagem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CalculadoraVariacaoPeso: variação de peso por dia, usada pelos indicadores das aplicações")
class CalculadoraVariacaoPesoTest {

    private static final LocalDate PRIMEIRO_NOV = LocalDate.of(2026, 11, 1);
    private static final LocalDate PRIMEIRO_DEZ = LocalDate.of(2026, 12, 1);

    private final CalculadoraVariacaoPeso calculadora = new CalculadoraVariacaoPeso();

    private static Pesagem pesagem(double pesoKg, LocalDate data) {
        Pesagem pesagem = new Pesagem();
        pesagem.setPesoKg(pesoKg);
        pesagem.setData(data);
        return pesagem;
    }

    @Nested
    @DisplayName("Requisito: variação entre a pesagem anterior e o peso atual")
    class PesagemAtual {

        @Test
        @DisplayName("Ganho: 300 kg para 315 kg em 30 dias = 0,5 kg/dia")
        void ganho() {
            ValorIndicador valor = calculadora.calcularPorDia(pesagem(300, PRIMEIRO_NOV), 315, PRIMEIRO_DEZ).orElseThrow();

            assertEquals(0.5, valor.valor(), 1e-9);
            assertEquals(30, valor.diasAvaliados());
        }

        @Test
        @DisplayName("Perda: 500 kg para 497 kg em 30 dias = -0,1 kg/dia")
        void perda() {
            ValorIndicador valor = calculadora.calcularPorDia(pesagem(500, PRIMEIRO_NOV), 497, PRIMEIRO_DEZ).orElseThrow();

            assertEquals(-0.1, valor.valor(), 1e-9);
        }

        @Test
        @DisplayName("Primeira pesagem (sem pesagem anterior): não há variação")
        void semPesagemAnterior() {
            assertTrue(calculadora.calcularPorDia(null, 315, PRIMEIRO_DEZ).isEmpty());
        }

        @Test
        @DisplayName("Mesma data ou data anterior à última pesagem: não há variação (evita divisão por zero)")
        void semIntervaloDeDias() {
            assertTrue(calculadora.calcularPorDia(pesagem(300, PRIMEIRO_DEZ), 310, PRIMEIRO_DEZ).isEmpty());
            assertTrue(calculadora.calcularPorDia(pesagem(300, PRIMEIRO_DEZ), 310, PRIMEIRO_DEZ.minusDays(1)).isEmpty());
        }
    }

    @Nested
    @DisplayName("Requisito: variação no histórico (primeira e última pesagem)")
    class Historico {

        @Test
        @DisplayName("300 kg para 330 kg em 30 dias = 1,0 kg/dia")
        void historico() {
            ValorIndicador valor = calculadora.calcularPorDia(pesagem(300, PRIMEIRO_NOV), pesagem(330, PRIMEIRO_DEZ)).orElseThrow();

            assertEquals(1.0, valor.valor(), 1e-9);
            assertEquals(30, valor.diasAvaliados());
        }

        @Test
        @DisplayName("Falta a primeira ou a última pesagem: não há variação")
        void faltaPesagem() {
            assertTrue(calculadora.calcularPorDia(null, pesagem(330, PRIMEIRO_DEZ)).isEmpty());
            assertTrue(calculadora.calcularPorDia(pesagem(300, PRIMEIRO_NOV), null).isEmpty());
        }
    }
}