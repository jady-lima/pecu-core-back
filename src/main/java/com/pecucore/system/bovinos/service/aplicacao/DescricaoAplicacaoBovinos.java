package com.pecucore.system.bovinos.service.aplicacao;

import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacao;
import com.pecucore.system.core.extensao.aplicacao.IdentidadeAplicacao;
import org.springframework.stereotype.Component;

@Component
public class DescricaoAplicacaoBovinos implements DescricaoAplicacao {

    private static final IdentidadeAplicacao IDENTIDADE =
            new IdentidadeAplicacao("PecuCore", "bovinos de corte", "brinco");

    @Override
    public IdentidadeAplicacao getIdentidade() {
        return IDENTIDADE;
    }
}
