package com.Pecucore.system.ovinos.service.agrupamento;


import com.Pecucore.system.ovinos.model.FinalidadeLoteOvino;
import com.pecucore.system.core.extensao.agrupamento.FaseLote;
import com.pecucore.system.core.extensao.agrupamento.PoliticaAgrupamento;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.StatusAnimal;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Component
public class AgrupamentoOvinos implements PoliticaAgrupamento {
    private static final List<FaseLote> FASES = Arrays.stream(FinalidadeLoteOvino.values()).map(AgrupamentoOvinos::paraFaseLote).toList();

    private static final Map<com.Pecucore.system.ovinos.model.FinalidadeLoteOvino, Meta> METAS_PADRAO = Map.of(
            com.Pecucore.system.ovinos.model.FinalidadeLoteOvino.CORDEIRO, Meta.minima(0.15),
            com.Pecucore.system.ovinos.model.FinalidadeLoteOvino.RECRIA, Meta.minima(0.12),
            com.Pecucore.system.ovinos.model.FinalidadeLoteOvino.TERMINACAO, Meta.minima(0.18)
    );

    private static final Set<FinalidadeLoteOvino> FASES_POR_IDADE = EnumSet.of(FinalidadeLoteOvino.CORDEIRO,FinalidadeLoteOvino.RECRIA, FinalidadeLoteOvino.TERMINACAO);

    private static final int IDADE_MAXIMA_CORDEIRO_MESES = 3;
    private static final int IDADE_MAXIMA_RECRIA_MESES = 5;

    private static final Set<StatusAnimal> SAIDAS =
            EnumSet.of(StatusAnimal.VENDIDO, StatusAnimal.OBITO, StatusAnimal.ABATIDO);


    @Autowired
    private Clock clock;


    @Override
    public List<FaseLote> getFases() {
        return FASES;
    }

    @Override
    public Optional<Meta> getMetaDaFase(String codigoFase){
        return FinalidadeLoteOvino.deCodigo(codigoFase).map(METAS_PADRAO::get);
    }


    @Override
    public Optional<String> sugerirFase(Animal animal) {
        if (!estaEmFasePorIdade(animal)) {
            return Optional.empty();
        }

        return animal.getIdadeMeses(LocalDate.now(clock))
                .map(idadeMeses -> paraFaseLote(definirFasePorIdade(idadeMeses)));
    }


    @Override
    public Set<StatusAnimal> getSaidasPossiveis() {
        return SAIDAS;
    }

    private boolean estaEmFasePorIdade(Animal animal) {
        return animal.getLote() != null && FinalidadeLoteOvino.deCodigo(animal.getLote().getFinalidade()).filter(FASES_POR_IDADE::contains).isPresent();
    }

    private FinalidadeLoteOvino definirFasePorIdade(long idadeMeses) {
        if (idadeMeses <= IDADE_MAXIMA_CORDEIRO_MESES) {
            return FinalidadeLoteOvino.CORDEIRO;
        }

        if (idadeMeses <= IDADE_MAXIMA_RECRIA_MESES) {
            return FinalidadeLoteOvino.RECRIA;
        }

        return FinalidadeLoteOvino.TERMINACAO;
    }
    private static FaseLote paraFaseLote(com.pecucore.system.bovinos.model.FinalidadeLote finalidade) {
        return new FaseLote(finalidade.name(), finalidade.getDescricao());
    }
}
