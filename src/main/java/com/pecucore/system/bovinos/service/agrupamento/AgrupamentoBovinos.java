package com.pecucore.system.bovinos.service.agrupamento;

import com.pecucore.system.bovinos.model.FinalidadeLote;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class AgrupamentoBovinos implements PoliticaAgrupamento {

    private static final List<FaseLote> FASES = Arrays.stream(FinalidadeLote.values()).map(AgrupamentoBovinos::paraFaseLote).toList();

    private static final Map<FinalidadeLote, Meta> METAS_PADRAO = Map.of(
            FinalidadeLote.CRIA, Meta.minima(0.6),
            FinalidadeLote.RECRIA, Meta.minima(0.4),
            FinalidadeLote.CORTE, Meta.minima(0.7)
    );

    private static final Set<FinalidadeLote> FASES_POR_IDADE = EnumSet.of(FinalidadeLote.CRIA, FinalidadeLote.RECRIA, FinalidadeLote.CORTE);

    private static final int IDADE_MAXIMA_CRIA_MESES = 8;
    private static final int IDADE_MAXIMA_RECRIA_MESES = 18;

    private static final Set<StatusAnimal> SAIDAS =
            EnumSet.of(StatusAnimal.VENDIDO, StatusAnimal.OBITO, StatusAnimal.ABATIDO);

    @Autowired
    private Clock clock;


    @Override
    public List<FaseLote> getFases() {
        return FASES;
    }

    @Override
    public Optional<Meta> getMetaDaFase(String codigoFase) {
        return FinalidadeLote.deCodigo(codigoFase).map(METAS_PADRAO::get);
    }

    @Override
    public Optional<FaseLote> sugerirFase(Animal animal) {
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
        return animal.getLote() != null && FinalidadeLote.deCodigo(animal.getLote().getFinalidade()).filter(FASES_POR_IDADE::contains).isPresent();
    }

    private FinalidadeLote definirFasePorIdade(long idadeMeses) {
        if (idadeMeses <= IDADE_MAXIMA_CRIA_MESES) {
            return FinalidadeLote.CRIA;
        }

        if (idadeMeses <= IDADE_MAXIMA_RECRIA_MESES) {
            return FinalidadeLote.RECRIA;
        }

        return FinalidadeLote.CORTE;
    }

    private static FaseLote paraFaseLote(FinalidadeLote finalidade) {
        return new FaseLote(finalidade.name(), finalidade.getDescricao());
    }
}
