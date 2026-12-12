package com.pecucore.system.core.service.alerta.verificador;

import com.pecucore.system.core.extensao.alerta.GatilhoAlerta;
import com.pecucore.system.core.extensao.alerta.OcorrenciaAlerta;
import com.pecucore.system.core.extensao.desempenho.DefinicaoIndicador;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.Lote;
import com.pecucore.system.core.model.Pesagem;
import com.pecucore.system.core.model.TipoAlertaNucleo;
import com.pecucore.system.core.service.alerta.RegraAlertaService;
import com.pecucore.system.core.service.lote.LoteService;
import com.pecucore.system.core.service.pesagem.PesagemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VerificadorDesempenhoForaMeta: alerta quando o desempenho fica fora da faixa da meta")
class VerificadorDesempenhoForaMetaTest {

    private static final Long ANIMAL_ID = 7L;
    private static final Long PESAGEM_ID = 10L;

    @Mock
    private PesagemService pesagemService;

    @Mock
    private LoteService loteService;

    @Mock
    private RegraAlertaService regraAlertaService;

    @Mock
    private IndicadorDesempenho indicadorDesempenho;

    @InjectMocks
    private VerificadorDesempenhoForaMeta verificador;

    private Lote lote;
    private Animal animal;

    @BeforeEach
    void setUp() {
        lote = new Lote();
        lote.setFinalidade("CRIA");

        animal = new Animal();
        ReflectionTestUtils.setField(animal, "id", ANIMAL_ID);
        animal.setLote(lote);

        lenient().when(indicadorDesempenho.getDefinicao()).thenReturn(new DefinicaoIndicador("GMD", "kg/dia"));
    }

    private void dadosUltimaPesagem(Double indiceDesempenho) {
        Pesagem pesagem = new Pesagem();
        ReflectionTestUtils.setField(pesagem, "id", PESAGEM_ID);
        pesagem.setIndiceDesempenho(indiceDesempenho);

        when(pesagemService.getUltimaPesagem(ANIMAL_ID)).thenReturn(Optional.of(pesagem));
    }

    private void dadosMetaCadastrada(Meta meta) {
        when(loteService.getMetaCadastrada(lote)).thenReturn(Optional.ofNullable(meta));
    }

    @Test
    @DisplayName("É um alerta do núcleo, verificado a cada pesagem registrada")
    void tipoEGatilho() {
        assertEquals(TipoAlertaNucleo.DESEMPENHO_FORA_META, verificador.getTipo());
        assertEquals(Set.of(GatilhoAlerta.PESAGEM_REGISTRADA), verificador.getGatilhos());
    }

    @Nested
    @DisplayName("Requisito: avisar quando o desempenho fica fora da faixa da meta")
    class ForaDaFaixa {

        @Test
        @DisplayName("Abaixo do mínimo: abre alerta citando o valor e o mínimo")
        void abaixoDoMinimo() {
            dadosMetaCadastrada(Meta.minima(0.6));
            dadosUltimaPesagem(0.4);

            OcorrenciaAlerta ocorrencia = verificador.avaliar(animal).orElseThrow();

            assertEquals("pesagem:10", ocorrencia.referencia());
            assertEquals("GMD abaixo da meta: o animal registrou 0,40 kg/dia, abaixo do mínimo de 0,60 kg/dia.",
                    ocorrencia.mensagem());
        }

        @Test
        @DisplayName("Acima do máximo: abre alerta citando o valor e o máximo (ex.: equino adulto ganhando peso demais)")
        void acimaDoMaximo() {
            dadosMetaCadastrada(Meta.faixa(-0.1, 0.1));
            dadosUltimaPesagem(0.3);

            OcorrenciaAlerta ocorrencia = verificador.avaliar(animal).orElseThrow();

            assertEquals("GMD acima da meta: o animal registrou 0,30 kg/dia, acima do máximo de 0,10 kg/dia.",
                    ocorrencia.mensagem());
        }

        @Test
        @DisplayName("Dentro da faixa: não abre alerta")
        void dentroDaFaixa() {
            dadosMetaCadastrada(Meta.faixa(-0.1, 0.1));
            dadosUltimaPesagem(0.05);

            assertTrue(verificador.avaliar(animal).isEmpty());
        }
    }

    @Nested
    @DisplayName("Requisito: meta usada pelo alerta (meta cadastrada, depois regra da propriedade, depois meta padrão)")
    class OrigemDaMeta {

        @Test
        @DisplayName("Meta cadastrada (do lote ou da fase) tem prioridade sobre a regra e a meta padrão")
        void metaCadastradaTemPrioridade() {
            dadosMetaCadastrada(Meta.minima(0.6));
            dadosUltimaPesagem(0.5);

            OcorrenciaAlerta ocorrencia = verificador.avaliar(animal).orElseThrow();

            assertTrue(ocorrencia.mensagem().contains("mínimo de 0,60"));
            verify(regraAlertaService, never()).getParametroAtivo(any(), any());
            verify(loteService, never()).getMetaPadrao(any());
        }

        @Test
        @DisplayName("Sem meta cadastrada: usa o parâmetro da regra de alerta da propriedade como mínimo")
        void usaRegraDaPropriedade() {
            dadosMetaCadastrada(null);
            when(regraAlertaService.getParametroAtivo(animal, TipoAlertaNucleo.DESEMPENHO_FORA_META))
                    .thenReturn(Optional.of(0.8));
            dadosUltimaPesagem(0.7);

            OcorrenciaAlerta ocorrencia = verificador.avaliar(animal).orElseThrow();

            assertTrue(ocorrencia.mensagem().contains("mínimo de 0,80"));
            verify(loteService, never()).getMetaPadrao(any());
        }

        @Test
        @DisplayName("Sem meta cadastrada nem regra: usa a meta padrão da aplicação")
        void usaMetaPadrao() {
            dadosMetaCadastrada(null);
            when(regraAlertaService.getParametroAtivo(animal, TipoAlertaNucleo.DESEMPENHO_FORA_META))
                    .thenReturn(Optional.empty());
            when(loteService.getMetaPadrao(lote)).thenReturn(Optional.of(Meta.minima(0.6)));
            dadosUltimaPesagem(0.5);

            OcorrenciaAlerta ocorrencia = verificador.avaliar(animal).orElseThrow();

            assertTrue(ocorrencia.mensagem().contains("mínimo de 0,60"));
        }

        @Test
        @DisplayName("Sem nenhuma meta: não abre alerta")
        void semMeta() {
            dadosMetaCadastrada(null);
            when(regraAlertaService.getParametroAtivo(animal, TipoAlertaNucleo.DESEMPENHO_FORA_META))
                    .thenReturn(Optional.empty());
            when(loteService.getMetaPadrao(lote)).thenReturn(Optional.empty());
            dadosUltimaPesagem(0.5);

            assertTrue(verificador.avaliar(animal).isEmpty());
        }
    }

    @Nested
    @DisplayName("Requisito: não avisar sem dados suficientes ou com o alerta desativado")
    class SemAlerta {

        @Test
        @DisplayName("Alerta desativado pela propriedade: não consulta meta nem pesagem")
        void alertaDesativado() {
            when(regraAlertaService.isAlertaDesativado(animal, TipoAlertaNucleo.DESEMPENHO_FORA_META))
                    .thenReturn(true);

            assertTrue(verificador.avaliar(animal).isEmpty());
            verifyNoInteractions(loteService, pesagemService);
        }

        @Test
        @DisplayName("Animal sem pesagem: não abre alerta")
        void semPesagem() {
            dadosMetaCadastrada(Meta.minima(0.6));
            when(pesagemService.getUltimaPesagem(ANIMAL_ID)).thenReturn(Optional.empty());

            assertTrue(verificador.avaliar(animal).isEmpty());
        }

        @Test
        @DisplayName("Primeira pesagem (sem índice calculado): não abre alerta")
        void primeiraPesagemSemIndice() {
            dadosMetaCadastrada(Meta.minima(0.6));
            dadosUltimaPesagem(null);

            assertTrue(verificador.avaliar(animal).isEmpty());
        }
    }
}