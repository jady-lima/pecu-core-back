package com.pecucore.system.equinos.service.sanidade;

import com.pecucore.system.core.extensao.sanitario.PoliticaRestricaoSanitaria;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.StatusAnimal;
import com.pecucore.system.core.model.Vacina;
import com.pecucore.system.core.model.Vacinacao;
import com.pecucore.system.core.service.vacinacao.VacinaService;
import com.pecucore.system.core.service.vacinacao.VacinacaoConsultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class RestricaoSanitariaEquinos implements PoliticaRestricaoSanitaria {

    private static final Set<StatusAnimal> STATUS_BLOQUEADOS = EnumSet.of(StatusAnimal.VENDIDO);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private VacinaService vacinaService;

    @Autowired
    private VacinacaoConsultaService vacinacaoConsultaService;

    @Override
    public LocalDate calcularFimCarencia(LocalDate dataAplicacao, int carenciaDias) {
        return dataAplicacao.plusDays(carenciaDias);
    }

    @Override
    public Set<StatusAnimal> getStatusBloqueadosNaCarencia() {
        return STATUS_BLOQUEADOS;
    }

    @Override
    public List<String> getRestricoesAdicionais(Animal animal, StatusAnimal novoStatus, LocalDate dataReferencia) {
        if (!STATUS_BLOQUEADOS.contains(novoStatus)) {
            return List.of();
        }

        List<Vacina> exigidas = vacinaService.getAllVacinasExigidasParaTransito();

        if (exigidas.isEmpty()) {
            return List.of();
        }

        Map<Long, Vacinacao> ultimaPorVacina = vacinacaoConsultaService
                .getUltimasVacinacoesByAnimalId(animal.getId())
                .stream()
                .collect(Collectors.toMap(vacinacao -> vacinacao.getVacina().getId(), Function.identity()));

        List<String> restricoes = new ArrayList<>();

        for (Vacina vacina : exigidas) {
            Vacinacao ultima = ultimaPorVacina.get(vacina.getId());

            if (ultima == null) {
                restricoes.add(vacina.getNome() + ": sem registro");
            } else if (ultima.getDataProximaDose() == null) {
                restricoes.add(vacina.getNome() + ": registro sem validade");
            } else if (ultima.getDataProximaDose().isBefore(dataReferencia)) {
                restricoes.add(vacina.getNome() + ": vencido em " + ultima.getDataProximaDose().format(DATA));
            }
        }

        return restricoes;
    }
}