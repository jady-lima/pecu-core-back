package com.pecucore.system.equinos.service.sanidade;

import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.Vacina;
import com.pecucore.system.core.model.Vacinacao;
import com.pecucore.system.core.service.vacinacao.VacinaService;
import com.pecucore.system.core.service.vacinacao.VacinacaoConsultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExigenciaTransitoService {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private VacinaService vacinaService;

    @Autowired
    private VacinacaoConsultaService vacinacaoConsultaService;

    public List<PendenciaTransito> getPendenciasTransito(Animal animal, LocalDate dataReferencia) {
        List<Vacina> exigidas = vacinaService.getAllVacinasExigidasParaTransito();

        if (exigidas.isEmpty()) {
            return List.of();
        }

        Map<Long, Vacinacao> ultimaPorVacina = vacinacaoConsultaService
                .getUltimasVacinacoesByAnimalId(animal.getId())
                .stream()
                .collect(Collectors.toMap(vacinacao -> vacinacao.getVacina().getId(), Function.identity()));

        List<PendenciaTransito> pendencias = new ArrayList<>();

        for (Vacina vacina : exigidas) {
            Vacinacao ultima = ultimaPorVacina.get(vacina.getId());

            if (ultima == null) {
                pendencias.add(new PendenciaTransito(vacina.getId(), vacina.getNome() + ": sem registro"));
            } else if (ultima.getDataProximaDose() == null) {
                pendencias.add(new PendenciaTransito(vacina.getId(), vacina.getNome() + ": registro sem validade"));
            } else if (ultima.getDataProximaDose().isBefore(dataReferencia)) {
                pendencias.add(new PendenciaTransito(vacina.getId(),
                        vacina.getNome() + ": vencido em " + ultima.getDataProximaDose().format(DATA)));
            }
        }

        return pendencias;
    }
}
