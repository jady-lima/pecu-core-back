package com.pecucore.system.core.service.alerta.verificador;

import com.pecucore.system.core.extensao.alerta.GatilhoAlerta;
import com.pecucore.system.core.extensao.alerta.OcorrenciaAlerta;
import com.pecucore.system.core.extensao.alerta.TipoAlerta;
import com.pecucore.system.core.extensao.alerta.VerificadorAlerta;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.Pesagem;
import com.pecucore.system.core.model.TipoAlertaNucleo;
import com.pecucore.system.core.service.alerta.RegraAlertaService;
import com.pecucore.system.core.service.lote.LoteService;
import com.pecucore.system.core.service.pesagem.PesagemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
public class VerificadorDesempenhoForaMeta implements VerificadorAlerta {

    @Autowired
    private PesagemService pesagemService;

    @Autowired
    private LoteService loteService;

    @Autowired
    private RegraAlertaService regraAlertaService;

    @Autowired
    private IndicadorDesempenho indicadorDesempenho;

    @Override
    public TipoAlerta getTipo() {
        return TipoAlertaNucleo.DESEMPENHO_FORA_META;
    }

    @Override
    public Set<GatilhoAlerta> getGatilhos() {
        return Set.of(GatilhoAlerta.PESAGEM_REGISTRADA);
    }

    @Override
    public Optional<OcorrenciaAlerta> avaliar(Animal animal) {
        if (regraAlertaService.isAlertaDesativado(animal, getTipo())) {
            return Optional.empty();
        }

        Optional<Meta> meta = loteService.getMetaCadastrada(animal.getLote())
                .or(() -> regraAlertaService.getParametroAtivo(animal, getTipo()).map(Meta::minima))
                .or(() -> loteService.getMetaPadrao(animal.getLote()));

        Optional<Pesagem> ultima = pesagemService.getUltimaPesagem(animal.getId());

        if (meta.isEmpty() || ultima.isEmpty() || ultima.get().getIndiceDesempenho() == null) {
            return Optional.empty();
        }

        Pesagem pesagem = ultima.get();
        double valor = pesagem.getIndiceDesempenho();

        return switch (meta.get().avaliar(valor)) {
            case DENTRO -> Optional.empty();
            case ABAIXO -> Optional.of(criarOcorrencia(pesagem, valor, "abaixo", "mínimo", meta.get().minimo()));
            case ACIMA -> Optional.of(criarOcorrencia(pesagem, valor, "acima", "máximo", meta.get().maximo()));
        };
    }

    private OcorrenciaAlerta criarOcorrencia(Pesagem pesagem, double valor, String posicao, String limite, double valorLimite) {
        String mensagem = indicadorDesempenho.getDefinicao().nome() + " " + posicao + " da meta: o animal registrou " + formatar(valor)
                + ", " + posicao + " do " + limite + " de " + formatar(valorLimite) + ".";

        return new OcorrenciaAlerta("pesagem:" + pesagem.getId(), mensagem);
    }

    private String formatar(double valor) {
        return FormatadorAlerta.indice(valor, indicadorDesempenho.getDefinicao().unidade());
    }
}
