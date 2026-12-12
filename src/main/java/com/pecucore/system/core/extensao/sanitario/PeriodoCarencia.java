package com.pecucore.system.core.extensao.sanitario;

import java.time.LocalDate;

public record PeriodoCarencia(LocalDate inicio, LocalDate fim) {

    public PeriodoCarencia {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("O período de carência precisa de início e fim.");
        }
        if (fim.isBefore(inicio)) {
            throw new IllegalArgumentException("O fim da carência não pode ser antes do início.");
        }
    }
}
