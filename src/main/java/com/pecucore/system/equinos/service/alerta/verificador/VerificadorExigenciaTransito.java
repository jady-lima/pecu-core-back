package com.pecucore.system.equinos.service.alerta.verificador;

import com.pecucore.system.core.extensao.alerta.GatilhoAlerta;
import com.pecucore.system.core.extensao.alerta.OcorrenciaAlerta;
import com.pecucore.system.core.extensao.alerta.TipoAlerta;
import com.pecucore.system.core.extensao.alerta.VerificadorAlerta;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.equinos.model.TipoAlertaEquinos;
import com.pecucore.system.equinos.service.sanidade.ExigenciaTransitoService;
import com.pecucore.system.equinos.service.sanidade.PendenciaTransito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class VerificadorExigenciaTransito implements VerificadorAlerta {

    @Autowired
    private ExigenciaTransitoService exigenciaTransitoService;

    @Autowired
    private Clock clock;

    @Override
    public TipoAlerta getTipo() {
        return TipoAlertaEquinos.EXIGENCIA_TRANSITO_PENDENTE;
    }

    @Override
    public Set<GatilhoAlerta> getGatilhos() {
        return Set.of(GatilhoAlerta.VACINACAO_REGISTRADA, GatilhoAlerta.ROTINA_DIARIA);
    }

    @Override
    public Optional<OcorrenciaAlerta> avaliar(Animal animal) {
        List<PendenciaTransito> pendencias =
                exigenciaTransitoService.getPendenciasTransito(animal, LocalDate.now(clock));

        if (pendencias.isEmpty()) {
            return Optional.empty();
        }

        String referencia = "transito:" + pendencias.stream()
                .map(pendencia -> String.valueOf(pendencia.vacinaId()))
                .collect(Collectors.joining(","));

        String mensagem = "Exigência para trânsito pendente: "
                + pendencias.stream().map(PendenciaTransito::descricao).collect(Collectors.joining("; "))
                + ". O animal não pode ser vendido até regularizar.";

        return Optional.of(new OcorrenciaAlerta(referencia, mensagem));
    }
}
