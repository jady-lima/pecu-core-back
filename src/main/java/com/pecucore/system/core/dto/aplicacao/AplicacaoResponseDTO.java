package com.pecucore.system.core.dto.aplicacao;

import com.pecucore.system.core.config.AgroCoreProperties.Aplicacao;
import com.pecucore.system.core.extensao.aplicacao.IdentidadeAplicacao;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;

/**
 * Aplicação ativa do framework, para o front mostrar os nomes certos
 * (ex.: "PecuCore", "brinco", "GMD" nos bovinos; "EquiCore", "microchip", "Variação de peso" nos equinos).
 */
public record AplicacaoResponseDTO(
        String codigo,
        String nomeSistema,
        String especie,
        String nomeIdentificador,
        String indicadorDesempenho,
        String unidadeIndicador
) {

    public AplicacaoResponseDTO(Aplicacao aplicacao, IdentidadeAplicacao identidade, IndicadorDesempenho indicador) {
        this(
                aplicacao.name(),
                identidade.nomeSistema(),
                identidade.especie(),
                identidade.nomeIdentificador(),
                indicador.getNome(),
                indicador.getUnidade()
        );
    }
}