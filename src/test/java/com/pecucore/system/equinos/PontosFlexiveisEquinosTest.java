package com.pecucore.system.equinos;

import com.pecucore.system.core.extensao.agrupamento.PoliticaAgrupamento;
import com.pecucore.system.core.extensao.agrupamento.PoliticaAgrupamentoContrato;
import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacao;
import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacaoContrato;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenhoContrato;
import com.pecucore.system.core.extensao.sanitario.PoliticaRestricaoSanitaria;
import com.pecucore.system.core.extensao.sanitario.PoliticaRestricaoSanitariaContrato;
import com.pecucore.system.core.service.calculo.CalculadoraVariacaoPeso;
import com.pecucore.system.core.service.vacinacao.VacinaService;
import com.pecucore.system.core.service.vacinacao.VacinacaoConsultaService;
import com.pecucore.system.equinos.service.agrupamento.AgrupamentoEquinos;
import com.pecucore.system.equinos.service.aplicacao.DescricaoAplicacaoEquinos;
import com.pecucore.system.equinos.service.desempenho.IndicadorDesempenhoEquinos;
import com.pecucore.system.equinos.service.sanidade.RestricaoSanitariaEquinos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;

import static org.mockito.Mockito.mock;

@DisplayName("Equinos cumprem os contratos dos pontos flexíveis do núcleo")
class PontosFlexiveisEquinosTest {

    @Nested
    @DisplayName("IndicadorDesempenho: IndicadorDesempenhoEquinos")
    class Indicador extends IndicadorDesempenhoContrato {

        @Override
        protected IndicadorDesempenho criarIndicador() {
            IndicadorDesempenhoEquinos indicador = new IndicadorDesempenhoEquinos();
            ReflectionTestUtils.setField(indicador, "calculadoraVariacaoPeso", new CalculadoraVariacaoPeso());
            return indicador;
        }
    }

    @Nested
    @DisplayName("PoliticaAgrupamento: AgrupamentoEquinos")
    class Agrupamento extends PoliticaAgrupamentoContrato {

        @Override
        protected PoliticaAgrupamento criarPolitica() {
            AgrupamentoEquinos politica = new AgrupamentoEquinos();
            ReflectionTestUtils.setField(politica, "clock", Clock.systemDefaultZone());
            return politica;
        }
    }

    @Nested
    @DisplayName("PoliticaRestricaoSanitaria: RestricaoSanitariaEquinos")
    class RestricaoSanitaria extends PoliticaRestricaoSanitariaContrato {

        @Override
        protected PoliticaRestricaoSanitaria criarPolitica() {
            // Sem vacinas/exames exigidos cadastrados: os mocks devolvem listas vazias.
            RestricaoSanitariaEquinos politica = new RestricaoSanitariaEquinos();
            ReflectionTestUtils.setField(politica, "vacinaService", mock(VacinaService.class));
            ReflectionTestUtils.setField(politica, "vacinacaoConsultaService", mock(VacinacaoConsultaService.class));
            return politica;
        }
    }

    @Nested
    @DisplayName("DescricaoAplicacao: DescricaoAplicacaoEquinos")
    class Descricao extends DescricaoAplicacaoContrato {

        @Override
        protected DescricaoAplicacao criarDescricao() {
            return new DescricaoAplicacaoEquinos();
        }
    }
}