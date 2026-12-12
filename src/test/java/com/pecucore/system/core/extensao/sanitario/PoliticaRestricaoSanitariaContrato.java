package com.pecucore.system.core.extensao.sanitario;

import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.StatusAnimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contrato do ponto flexível PoliticaRestricaoSanitaria: o que o núcleo espera de qualquer implementação.
 *
 * Uso no núcleo:
 * - VacinacaoService e MedicamentoService gravam o fim de calcularPeriodoCarencia(data, carenciaDias);
 *   a carência pode ser 0 (os DTOs aceitam @PositiveOrZero).
 * - VacinacaoConsultaService e MedicamentoConsultaService: carência vigente = fim DEPOIS de hoje.
 * - CarenciaService: getStatusBloqueadosNaCarencia() decide quais saídas são barradas.
 */
public abstract class PoliticaRestricaoSanitariaContrato {

    private static final LocalDate APLICACAO = LocalDate.of(2026, 9, 1);

    protected PoliticaRestricaoSanitaria politica;

    protected abstract PoliticaRestricaoSanitaria criarPolitica();

    @BeforeEach
    public void prepararPolitica() {
        politica = criarPolitica();
    }

    @Test
    @DisplayName("Período de carência existe e começa na data de aplicação")
    public void periodoComecaNaAplicacao() {
        for (int dias : new int[] {0, 1, 7, 30, 120}) {
            PeriodoCarencia periodo = politica.calcularPeriodoCarencia(APLICACAO, dias);

            assertNotNull(periodo, "Carência de " + dias + " dias sem período");
            assertEquals(APLICACAO, periodo.inicio(), "Carência de " + dias + " dias começou em " + periodo.inicio());
        }
    }

    @Test
    @DisplayName("Carência de 0 dias não deixa o animal em carência")
    public void carenciaZeroNaoBloqueia() {
        assertFalse(politica.calcularPeriodoCarencia(APLICACAO, 0).fim().isAfter(APLICACAO));
    }

    @Test
    @DisplayName("Carência positiva deixa o animal em carência depois da aplicação")
    public void carenciaPositivaBloqueia() {
        assertTrue(politica.calcularPeriodoCarencia(APLICACAO, 1).fim().isAfter(APLICACAO));
    }

    @Test
    @DisplayName("Carência maior nunca termina antes de uma carência menor")
    public void carenciaMaiorTerminaDepois() {
        LocalDate fimAnterior = politica.calcularPeriodoCarencia(APLICACAO, 0).fim();

        for (int dias = 1; dias <= 120; dias++) {
            LocalDate fim = politica.calcularPeriodoCarencia(APLICACAO, dias).fim();

            assertFalse(fim.isBefore(fimAnterior),
                    "Carência de " + dias + " dias termina antes da de " + (dias - 1) + " dias");
            fimAnterior = fim;
        }
    }

    @Test
    @DisplayName("Status bloqueados na carência: conjunto definido e sem ATIVO (ATIVO não é uma saída)")
    public void statusBloqueadosValidos() {
        Set<StatusAnimal> bloqueados = politica.getStatusBloqueadosNaCarencia();

        assertNotNull(bloqueados);
        assertFalse(bloqueados.contains(StatusAnimal.ATIVO));
    }


    @Test
    @DisplayName("Restrições adicionais: lista definida (vazia = sem restrição), sem erro e só do status pedido")
    public void restricoesAdicionaisDefinidas() {
        Animal animal = new Animal();
        animal.setStatus(StatusAnimal.ATIVO);

        for (StatusAnimal status : StatusAnimal.values()) {
            if (status == StatusAnimal.ATIVO) {
                continue;
            }
            List<RestricaoSanitaria> restricoes = assertDoesNotThrow(
                    () -> politica.getRestricoesAdicionais(animal, status, APLICACAO), "Status " + status);

            assertNotNull(restricoes, "Status " + status);
            restricoes.forEach(restricao -> assertEquals(status, restricao.statusBloqueado(), "Status " + status));
        }
    }
}