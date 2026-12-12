package com.pecucore.system.core.service.analise;

import com.pecucore.system.core.service.alimentacao.AlimentacaoService;
import com.pecucore.system.core.service.animal.AnimalService;
import com.pecucore.system.core.service.lote.LoteService;
import com.pecucore.system.core.service.medicamento.MedicamentoService;
import com.pecucore.system.core.service.vacinacao.VacinacaoService;
import com.pecucore.system.core.service.sanidade.CarenciaService;
import com.pecucore.system.core.dto.analise.AlertaContextoDTO;
import com.pecucore.system.core.dto.analise.AlimentacaoContextoDTO;
import com.pecucore.system.core.dto.analise.ContextoAnaliseAnimalDTO;
import com.pecucore.system.core.dto.analise.DadosAnimalDTO;
import com.pecucore.system.core.dto.analise.DesempenhoContextoDTO;
import com.pecucore.system.core.dto.analise.MedicamentoContextoDTO;
import com.pecucore.system.core.dto.analise.PesagemContextoDTO;
import com.pecucore.system.core.dto.analise.ResumoCustoDTO;
import com.pecucore.system.core.dto.analise.VacinacaoContextoDTO;
import com.pecucore.system.core.exception.DadosInsuficientesException;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.Medicamento;
import com.pecucore.system.core.model.Pesagem;
import com.pecucore.system.core.model.Usuario;
import com.pecucore.system.core.model.Vacinacao;
import com.pecucore.system.core.service.alerta.AlertaService;
import com.pecucore.system.core.extensao.desempenho.DefinicaoIndicador;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.extensao.desempenho.ResultadoMeta;
import com.pecucore.system.core.extensao.desempenho.ValorIndicador;


import com.pecucore.system.core.service.calculo.CalculadoraEstatisticasLote;
import com.pecucore.system.core.service.custo.RateioCustoService;
import com.pecucore.system.core.service.pesagem.PesagemService;
import com.pecucore.system.core.service.politica.PoliticaVisibilidadeFinanceira;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class ContextoAnaliseService {


    @Autowired
    private AnimalService animalService;

    @Autowired
    private IndicadorDesempenho indicadorDesempenho;

    @Autowired
    private CalculadoraEstatisticasLote calculadoraEstatisticasLote;

    @Autowired
    private PoliticaVisibilidadeFinanceira politicaVisibilidadeFinanceira;

    @Autowired
    private PesagemService pesagemService;

    @Autowired
    private AlimentacaoService alimentacaoService;

    @Autowired
    private VacinacaoService vacinacaoService;

    @Autowired
    private MedicamentoService medicamentoService;

    @Autowired
    private AlertaService alertaService;

    @Autowired
    private RateioCustoService rateioCustoService;

    @Autowired
    private LoteService loteService;

    @Autowired
    private CarenciaService carenciaService;

    @Transactional(readOnly = true)
    public ContextoAnaliseAnimalDTO montarIndividual(Long animalId, Usuario usuarioLogado) {
        Animal animal = animalService.getAnimalById(animalId, usuarioLogado);

        return montarContextoAnimal(animal, usuarioLogado);
    }


    private ContextoAnaliseAnimalDTO montarContextoAnimal(Animal animal, Usuario usuarioLogado) {
        Long animalId = animal.getId();
        LocalDate hoje = LocalDate.now();

        List<Pesagem> pesagens = pesagemService.getHistoricoByAnimalId(animalId);

        if (pesagens.size() < RequisitosAnalise.MINIMO_PESAGENS) {
            throw new DadosInsuficientesException(
                "O animal precisa possuir pelo menos " + RequisitosAnalise.MINIMO_PESAGENS + " pesagens para gerar a análise."
            );
        }

        List<Vacinacao> vacinacoes = vacinacaoService.getHistoricoByAnimalId(animalId);
        List<Medicamento> medicamentos = medicamentoService.getHistoricoByAnimalId(animalId);
        boolean emCarencia = carenciaService.estaEmCarencia(animalId);

        return new ContextoAnaliseAnimalDTO(
            hoje,
            new DadosAnimalDTO(animal, emCarencia, hoje),
            montarDesempenho(animal, pesagens),
            pesagens.stream().map(PesagemContextoDTO::new).toList(),
            alimentacaoService.getHistoricoByAnimalId(animalId).stream().map(AlimentacaoContextoDTO::new).toList(),
            vacinacoes.stream().map(VacinacaoContextoDTO::new).toList(),
            medicamentos.stream().map(MedicamentoContextoDTO::new).toList(),
            montarAlertas(animalId, usuarioLogado),
            montarCustos(animal, usuarioLogado)
        );
    }

    private DesempenhoContextoDTO montarDesempenho(Animal animal, List<Pesagem> pesagens) {
        Pesagem primeiraPesagem = pesagens.get(0);
        Pesagem ultimaPesagem = pesagens.get(pesagens.size() - 1);

        Double indicePeriodo = indicadorDesempenho.calcularHistorico(primeiraPesagem, ultimaPesagem)
                .map(ValorIndicador::valor)
                .orElse(null);
        long diasAvaliados = ChronoUnit.DAYS.between(primeiraPesagem.getData(), ultimaPesagem.getData());

        Optional<Meta> meta = loteService.getMetaDesempenho(animal.getLote());
        Double indiceMeta = meta.map(Meta::minimo).orElse(null);

        Double percentualDaMeta = calculadoraEstatisticasLote.calcularPercentualDaReferencia(indicePeriodo, indiceMeta);
        ResultadoMeta resultadoMeta =
                meta.isPresent() && indicePeriodo != null ? meta.get().avaliar(indicePeriodo) : null;

        DefinicaoIndicador definicao = indicadorDesempenho.getDefinicao();

        return new DesempenhoContextoDTO(
                definicao.nome(),
                definicao.unidade(),
                indicePeriodo,
                diasAvaliados,
                indiceMeta,
                meta.map(Meta::maximo).orElse(null),
                percentualDaMeta,
                resultadoMeta
        );
    }

    private List<AlertaContextoDTO> montarAlertas(Long animalId, Usuario usuarioLogado) {
        return alertaService.getHistoricoByAnimalId(animalId, usuarioLogado).stream()
                    .map(AlertaContextoDTO::new)
                    .toList();
    }

    private ResumoCustoDTO montarCustos(Animal animal, Usuario usuarioLogado) {
        if (!politicaVisibilidadeFinanceira.podeVerDadosFinanceiros(usuarioLogado)) {
            return null;
        }

        return new ResumoCustoDTO(rateioCustoService.calcularRateio(animal));
    }


}
