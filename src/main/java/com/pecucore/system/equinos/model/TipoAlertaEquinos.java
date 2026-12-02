package com.pecucore.system.equinos.model;

import com.pecucore.system.core.extensao.alerta.TipoAlerta;
import com.pecucore.system.core.model.SeveridadeAlerta;
import com.pecucore.system.core.model.UnidadeParametro;

import java.util.Optional;

public enum TipoAlertaEquinos implements TipoAlerta {
    EXIGENCIA_TRANSITO_PENDENTE(SeveridadeAlerta.ALTA);

    private final SeveridadeAlerta severidade;

    TipoAlertaEquinos(SeveridadeAlerta severidade) {
        this.severidade = severidade;
    }

    @Override
    public String getCodigo() {
        return name();
    }

    @Override
    public SeveridadeAlerta getSeveridade() {
        return severidade;
    }

    @Override
    public boolean isFinanceiro() {
        return false;
    }

    @Override
    public UnidadeParametro getUnidadeParametro() {
        return UnidadeParametro.NENHUM;
    }

    @Override
    public Optional<Double> getParametroPadrao() {
        return Optional.empty();
    }
}
