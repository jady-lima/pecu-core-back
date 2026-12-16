package com.pecucore.system.ovinos.service.aplicacao;

import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacao;
import com.pecucore.system.core.extensao.aplicacao.IdentidadeAplicacao;
import org.springframework.stereotype.Component;



@Component
public class DescricaoAplicacaoOvinos implements DescricaoAplicacao{

    private static final com.pecucore.system.core.extensao.aplicacao.IdentidadeAplicacao IDENTIDADE =
            new IdentidadeAplicacao("OvinoCore", "ovinos", "brinco");

    @Override
    public IdentidadeAplicacao getIdentidade() {
        return IDENTIDADE;
    }
}


