package com.pecucore.system.equinos.service.aplicacao;

import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacao;
import com.pecucore.system.core.extensao.aplicacao.IdentidadeAplicacao;
import org.springframework.stereotype.Component;

@Component
public class DescricaoAplicacaoEquinos implements DescricaoAplicacao {

    private static final IdentidadeAplicacao IDENTIDADE =
            new IdentidadeAplicacao("EquiCore", "equinos", "microchip");

    @Override
    public IdentidadeAplicacao getIdentidade() {
        return IDENTIDADE;
    }
}
