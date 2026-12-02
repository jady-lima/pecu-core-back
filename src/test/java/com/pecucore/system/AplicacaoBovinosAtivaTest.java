package com.pecucore.system;

import com.pecucore.system.bovinos.service.agrupamento.AgrupamentoBovinos;
import com.pecucore.system.bovinos.service.aplicacao.DescricaoAplicacaoBovinos;
import com.pecucore.system.bovinos.service.desempenho.IndicadorDesempenhoBovinos;
import com.pecucore.system.bovinos.service.sanidade.RestricaoSanitariaBovinos;
import com.pecucore.system.core.dto.meta.MetaFaseRequestDTO;
import com.pecucore.system.core.exception.RegraNegocioException;
import com.pecucore.system.core.extensao.agrupamento.FaseLote;
import com.pecucore.system.core.extensao.agrupamento.PoliticaAgrupamento;
import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacao;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.extensao.sanitario.PoliticaRestricaoSanitaria;
import com.pecucore.system.core.model.Lote;
import com.pecucore.system.core.model.StatusAnimal;
import com.pecucore.system.core.service.animal.AnimalService;
import com.pecucore.system.core.service.lote.LoteService;
import com.pecucore.system.core.service.lote.MetaFaseService;
import com.pecucore.system.core.controller.AplicacaoController;
import com.pecucore.system.core.dto.aplicacao.AplicacaoResponseDTO;
import com.pecucore.system.equinos.EquinosConfig;
import com.pecucore.system.equinos.service.agrupamento.AgrupamentoEquinos;
import com.pecucore.system.equinos.service.desempenho.IndicadorDesempenhoEquinos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "agrocore.aplicacao=bovinos",
        "spring.datasource.url=jdbc:h2:mem:agrocore-bovinos;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
@Transactional
@DisplayName("Framework: com agrocore.aplicacao=bovinos, o sistema sobe com as regras dos bovinos")
class AplicacaoBovinosAtivaTest {

    @Autowired
    private ApplicationContext contexto;

    @Autowired
    private AplicacaoController aplicacaoController;

    @Autowired
    private IndicadorDesempenho indicadorDesempenho;

    @Autowired
    private PoliticaAgrupamento politicaAgrupamento;

    @Autowired
    private PoliticaRestricaoSanitaria politicaRestricaoSanitaria;

    @Autowired
    private DescricaoAplicacao descricaoAplicacao;

    @Autowired
    private LoteService loteService;

    @Autowired
    private AnimalService animalService;

    @Autowired
    private MetaFaseService metaFaseService;

    @Test
    @DisplayName("Cada ponto flexível recebe a implementação dos bovinos")
    void pontosFlexiveisDosBovinos() {
        assertInstanceOf(IndicadorDesempenhoBovinos.class, indicadorDesempenho);
        assertInstanceOf(AgrupamentoBovinos.class, politicaAgrupamento);
        assertInstanceOf(RestricaoSanitariaBovinos.class, politicaRestricaoSanitaria);
        assertInstanceOf(DescricaoAplicacaoBovinos.class, descricaoAplicacao);
    }

    @Test
    @DisplayName("Nenhum componente dos equinos é carregado")
    void equinosDesligados() {
        assertTrue(contexto.getBeansOfType(EquinosConfig.class).isEmpty());
        assertTrue(contexto.getBeansOfType(IndicadorDesempenhoEquinos.class).isEmpty());
        assertTrue(contexto.getBeansOfType(AgrupamentoEquinos.class).isEmpty());
    }

    @Test
    @DisplayName("O núcleo usa as fases e as saídas dos bovinos (com abate)")
    void nucleoUsaRegrasDosBovinos() {
        assertEquals(List.of("CRIA", "RECRIA", "CORTE", "REPRODUCAO", "QUARENTENA", "DESMAME"),
                loteService.getAllFasesLote().stream().map(FaseLote::codigo).toList());
        assertEquals(List.of(StatusAnimal.VENDIDO, StatusAnimal.OBITO, StatusAnimal.ABATIDO),
                animalService.getAllSaidasAnimal());
    }

    @Test
    @DisplayName("Sem meta cadastrada, o lote usa a meta padrão da fase; fases sem padrão ficam sem meta")
    void metaPadraoDaFase() {
        Lote lote = new Lote();
        lote.setFinalidade("CORTE");

        assertEquals(Optional.of(Meta.minima(0.7)), loteService.getMetaDesempenho(lote));

        lote.setFinalidade("QUARENTENA");

        assertTrue(loteService.getMetaDesempenho(lote).isEmpty());
    }

    @Test
    @DisplayName("Meta para uma fase que só existe nos equinos é recusada")
    void faseDosEquinosRecusada() {
        assertThrows(RegraNegocioException.class,
                () -> metaFaseService.createMetaFase(new MetaFaseRequestDTO("POTRO", 0.5, 0.9)));
    }

    @Test
    @DisplayName("GET /aplicacao informa ao front os nomes dos bovinos (PecuCore, brinco, GMD)")
    void endpointAplicacaoDosBovinos() {
        assertEquals(
                new AplicacaoResponseDTO("BOVINOS", "PecuCore", "bovinos de corte", "brinco", "GMD", "kg/dia"),
                aplicacaoController.getAplicacao().getBody());
    }
}