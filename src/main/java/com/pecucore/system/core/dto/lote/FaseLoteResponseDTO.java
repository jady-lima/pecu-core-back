package com.pecucore.system.core.dto.lote;

import com.pecucore.system.core.extensao.agrupamento.FaseLote;
import com.pecucore.system.core.extensao.desempenho.Meta;

import java.util.Optional;

/**
 * Fase do lote, com a meta padrão da aplicação para a fase (ex.: NRC 2007 nos equinos).
 * Os limites da meta padrão vêm nulos quando a aplicação não define meta para a fase.
 */
public record FaseLoteResponseDTO(
        String codigo,
        String descricao,
        Double metaPadraoMinima,
        Double metaPadraoMaxima
) {

    public FaseLoteResponseDTO(FaseLote fase, Optional<Meta> metaPadrao) {
        this(
                fase.codigo(),
                fase.descricao(),
                metaPadrao.map(Meta::minimo).orElse(null),
                metaPadrao.map(Meta::maximo).orElse(null)
        );
    }
}