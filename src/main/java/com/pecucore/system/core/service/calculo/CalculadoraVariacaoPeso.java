package com.pecucore.system.core.service.calculo;

import com.pecucore.system.core.extensao.desempenho.ValorIndicador;
import com.pecucore.system.core.model.Pesagem;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class CalculadoraVariacaoPeso {

    public Optional<ValorIndicador> calcularPorDia(Pesagem pesagemAnterior, double pesoAtualKg, LocalDate dataAtual) {
        if (pesagemAnterior == null) {
            return Optional.empty();
        }

        return calcularPorDia(pesagemAnterior.getPesoKg(), pesoAtualKg, pesagemAnterior.getData(), dataAtual);
    }

    public Optional<ValorIndicador> calcularPorDia(Pesagem primeiraPesagem, Pesagem ultimaPesagem) {
        if (primeiraPesagem == null || ultimaPesagem == null) {
            return Optional.empty();
        }

        return calcularPorDia(
            primeiraPesagem.getPesoKg(),
            ultimaPesagem.getPesoKg(),
            primeiraPesagem.getData(),
            ultimaPesagem.getData()
        );
    }

    private Optional<ValorIndicador> calcularPorDia(double pesoInicialKg, double pesoFinalKg, LocalDate dataInicial, LocalDate dataFinal) {
        long dias = ChronoUnit.DAYS.between(dataInicial, dataFinal);

        if (dias <= 0) {
            return Optional.empty();
        }

        return Optional.of(new ValorIndicador((pesoFinalKg - pesoInicialKg) / dias, dias));
    }
}
