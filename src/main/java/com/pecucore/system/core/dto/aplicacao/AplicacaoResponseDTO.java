package com.pecucore.system.core.dto.aplicacao;

import com.pecucore.system.core.config.AgroCoreProperties.Aplicacao;
import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacao;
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

    public AplicacaoResponseDTO(Aplicacao aplicacao, DescricaoAplicacao descricao, IndicadorDesempenho indicador) {
        this(
                aplicacao.name(),
                descricao.getNomeSistema(),
                descricao.getEspecie(),
                descricao.getNomeIdentificador(),
                indicador.getNome(),
                indicador.getUnidade()
        );
    }
}