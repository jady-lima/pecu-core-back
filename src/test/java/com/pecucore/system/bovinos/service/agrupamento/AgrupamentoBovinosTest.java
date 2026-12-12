package com.pecucore.system.bovinos.service.agrupamento;

import com.pecucore.system.core.extensao.agrupamento.FaseLote;
import com.pecucore.system.core.extensao.desempenho.Meta;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.Lote;
import com.pecucore.system.core.model.StatusAnimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AgrupamentoBovinos: fases, metas padrão e saídas dos bovinos de corte")
class AgrupamentoBovinosTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    private final AgrupamentoBovinos agrupamento = new AgrupamentoBovinos();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(agrupamento, "clock", CLOCK);
    }

    private static Animal animal(Integer idadeMeses, String faseDoLote) {
        Animal animal = new Animal();

        if (idadeMeses != null) {
            animal.setDataNascimento(LocalDate.now(CLOCK).minusMonths(idadeMeses));
        }

        if (faseDoLote != null) {
            Lote lote = new Lote();
            lote.setFinalidade(faseDoLote);
            animal.setLote(lote);
        }

        return animal;
    }

    @Nested
    @DisplayName("Requisito: metas padrão de GMD (critério do projeto)")
    class MetasPadrao {

        @Test
        @DisplayName("Cria, recria e corte têm meta mínima de 0,6, 0,4 e 0,7 kg/dia, sem máximo")
        void criaRecriaCorte() {
            Meta cria = agrupamento.getMetaDaFase("CRIA").orElseThrow();
            Meta recria = agrupamento.getMetaDaFase("RECRIA").orElseThrow();
            Meta corte = agrupamento.getMetaDaFase("CORTE").orElseThrow();

            assertEquals(0.6, cria.minimo());
            assertEquals(0.4, recria.minimo());
            assertEquals(0.7, corte.minimo());
            assertNull(cria.maximo());
            assertNull(recria.maximo());
            assertNull(corte.maximo());
        }

        @Test
        @DisplayName("Reprodução, quarentena e desmame não têm meta padrão")
        void demaisFasesSemMeta() {
            assertTrue(agrupamento.getMetaDaFase("REPRODUCAO").isEmpty());
            assertTrue(agrupamento.getMetaDaFase("QUARENTENA").isEmpty());
            assertTrue(agrupamento.getMetaDaFase("DESMAME").isEmpty());
        }

        @Test
        @DisplayName("Fase que não é dos bovinos (ENGORDA, removida; POTRO, dos equinos) não tem meta")
        void faseInexistente() {
            assertTrue(agrupamento.getMetaDaFase("ENGORDA").isEmpty());
            assertTrue(agrupamento.getMetaDaFase("POTRO").isEmpty());
        }
    }

    @Nested
    @DisplayName("Requisito: fases do lote e sugestão de fase pela idade")
    class Fases {

        @Test
        @DisplayName("As fases são cria, recria, corte, reprodução, quarentena e desmame (engorda foi unida a corte)")
        void fasesDosBovinos() {
            Set<String> codigos = Set.copyOf(agrupamento.getFases().stream().map(FaseLote::codigo).toList());

            assertEquals(Set.of("CRIA", "RECRIA", "CORTE", "REPRODUCAO", "QUARENTENA", "DESMAME"), codigos);
        }

        @Test
        @DisplayName("Sugere a fase pela idade: até 8 meses cria, até 18 recria, acima disso corte")
        void sugerePelaIdade() {
            assertEquals(Optional.of("CRIA"), agrupamento.sugerirFase(animal(8, "RECRIA")).map(FaseLote::codigo));
            assertEquals(Optional.of("RECRIA"), agrupamento.sugerirFase(animal(9, "CRIA")).map(FaseLote::codigo));
            assertEquals(Optional.of("RECRIA"), agrupamento.sugerirFase(animal(18, "CRIA")).map(FaseLote::codigo));
            assertEquals(Optional.of("CORTE"), agrupamento.sugerirFase(animal(19, "RECRIA")).map(FaseLote::codigo));
        }

        @Test
        @DisplayName("Lote fora das fases por idade (ex.: reprodução): não sugere mudança")
        void loteForaDasFasesPorIdade() {
            assertTrue(agrupamento.sugerirFase(animal(24, "REPRODUCAO")).isEmpty());
        }

        @Test
        @DisplayName("Animal sem lote ou sem data de nascimento: não sugere fase")
        void semLoteOuSemNascimento() {
            assertTrue(agrupamento.sugerirFase(animal(12, null)).isEmpty());
            assertTrue(agrupamento.sugerirFase(animal(null, "CRIA")).isEmpty());
        }
    }

    @Test
    @DisplayName("Requisito: saídas do rebanho dos bovinos são venda, óbito e abate")
    void saidas() {
        assertEquals(Set.of(StatusAnimal.VENDIDO, StatusAnimal.OBITO, StatusAnimal.ABATIDO),
                agrupamento.getSaidasPossiveis());
    }
}