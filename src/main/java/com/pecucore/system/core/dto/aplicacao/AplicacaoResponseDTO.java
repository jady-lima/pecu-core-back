package com.pecucore.system.core.dto.aplicacao;

import com.pecucore.system.core.extensao.aplicacao.IdentidadeAplicacao;
import com.pecucore.system.core.extensao.desempenho.DefinicaoIndicador;

import java.util.Locale;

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

    public AplicacaoResponseDTO(String aplicacao, IdentidadeAplicacao identidade, DefinicaoIndicador indicador) {
        this(
                aplicacao.toUpperCase(Locale.ROOT),
                identidade.nomeSistema(),
                identidade.especie(),
                identidade.nomeIdentificador(),
                indicador.nome(),
                indicador.unidade()
        );
    }
}