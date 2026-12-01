package com.pecucore.system.equinos.service.alerta.verificador;

import com.pecucore.system.core.extensao.alerta.GatilhoAlerta;
import com.pecucore.system.core.extensao.alerta.OcorrenciaAlerta;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.equinos.model.TipoAlertaEquinos;
import com.pecucore.system.equinos.service.sanidade.ExigenciaTransitoService;
import com.pecucore.system.equinos.service.sanidade.PendenciaTransito;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("VerificadorExigenciaTransito: alerta de vacina ou exame exigido para trânsito pendente")
class VerificadorExigenciaTransitoTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    @Mock
    private ExigenciaTransitoService exigenciaTransitoService;

    private VerificadorExigenciaTransito verificador;

    private Animal animal;

    @BeforeEach
    void setUp() {
        verificador = new VerificadorExigenciaTransito();
        ReflectionTestUtils.setField(verificador, "exigenciaTransitoService", exigenciaTransitoService);
        ReflectionTestUtils.setField(verificador, "clock", CLOCK);

        animal = new Animal();
    }

    @Test
    @DisplayName("É um alerta próprio dos equinos, verificado ao registrar vacina e na rotina diária")
    void tipoEGatilhos() {
        assertEquals(TipoAlertaEquinos.EXIGENCIA_TRANSITO_PENDENTE, verificador.getTipo());
        assertEquals(Set.of(GatilhoAlerta.VACINACAO_REGISTRADA, GatilhoAlerta.ROTINA_DIARIA), verificador.getGatilhos());
    }

    @Nested
    @DisplayName("Requisito: avisar quando falta vacina ou exame exigido em dia (consultado na data de hoje)")
    class Pendencias {

        @Test
        @DisplayName("Com pendências: abre um alerta listando todas e avisando que a venda está bloqueada")
        void comPendencias() {
            when(exigenciaTransitoService.getPendenciasTransito(animal, HOJE)).thenReturn(List.of(
                    new PendenciaTransito(1L, "EXAME AIE: sem registro"),
                    new PendenciaTransito(2L, "EXAME MORMO: vencido em 01/11/2026")
            ));

            OcorrenciaAlerta ocorrencia = verificador.avaliar(animal).orElseThrow();

            assertEquals("transito:1,2", ocorrencia.referencia());
            assertEquals("Exigência para trânsito pendente: EXAME AIE: sem registro; EXAME MORMO: vencido em 01/11/2026."
                    + " O animal não pode ser vendido até regularizar.", ocorrencia.mensagem());
        }

        @Test
        @DisplayName("Sem pendências: não abre alerta")
        void semPendencias() {
            when(exigenciaTransitoService.getPendenciasTransito(animal, HOJE)).thenReturn(List.of());

            assertTrue(verificador.avaliar(animal).isEmpty());
        }
    }
}