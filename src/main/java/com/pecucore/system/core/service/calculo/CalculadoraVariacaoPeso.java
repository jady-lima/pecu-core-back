package com.pecucore.system.core.service.calculo;

import com.pecucore.system.core.model.Pesagem;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class CalculadoraVariacaoPeso {

    public Double calcularPorDia(Pesagem pesagemAnterior, double pesoAtualKg, LocalDate dataAtual) {
        if (pesagemAnterior == null) {
            return null;
        }

        return calcularPorDia(pesagemAnterior.getPesoKg(), pesoAtualKg, pesagemAnterior.getData(), dataAtual);
    }

    public Double calcularPorDia(Pesagem primeiraPesagem, Pesagem ultimaPesagem) {
        if (primeiraPesagem == null || ultimaPesagem == null) {
            return null;
        }

        return calcularPorDia(
            primeiraPesagem.getPesoKg(),
            ultimaPesagem.getPesoKg(),
            primeiraPesagem.getData(),
            ultimaPesagem.getData()
        );
    }

    private Double calcularPorDia(double pesoInicialKg, double pesoFinalKg, LocalDate dataInicial, LocalDate dataFinal) {
        long dias = ChronoUnit.DAYS.between(dataInicial, dataFinal);

        if (dias <= 0) {
            return null;
        }

        return (pesoFinalKg - pesoInicialKg) / dias;
    }
}
