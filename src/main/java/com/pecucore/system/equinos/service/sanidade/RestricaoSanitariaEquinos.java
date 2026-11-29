package com.pecucore.system.equinos.service.sanidade;

import com.pecucore.system.core.extensao.sanitario.PoliticaRestricaoSanitaria;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.StatusAnimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Component
public class RestricaoSanitariaEquinos implements PoliticaRestricaoSanitaria {

    private static final Set<StatusAnimal> STATUS_BLOQUEADOS = EnumSet.of(StatusAnimal.VENDIDO);

    @Autowired
    private ExigenciaTransitoService exigenciaTransitoService;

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

        return exigenciaTransitoService.getPendenciasTransito(animal, dataReferencia).stream()
                .map(PendenciaTransito::descricao)
                .toList();
    }
}
