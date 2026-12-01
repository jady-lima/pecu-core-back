package com.pecucore.system.core.service.alerta.verificador;

import com.pecucore.system.core.extensao.alerta.GatilhoAlerta;
import com.pecucore.system.core.extensao.alerta.OcorrenciaAlerta;
import com.pecucore.system.core.model.Animal;
import com.pecucore.system.core.model.TipoAlertaNucleo;
import com.pecucore.system.core.service.sanidade.CarenciaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("VerificadorPeriodoCarencia: alerta enquanto o animal está em carência")
class VerificadorPeriodoCarenciaTest {

    private static final Long ANIMAL_ID = 7L;

    @Mock
    private CarenciaService carenciaService;

    @InjectMocks
    private VerificadorPeriodoCarencia verificador;

    private Animal animal;

    @BeforeEach
    void setUp() {
        animal = new Animal();
        ReflectionTestUtils.setField(animal, "id", ANIMAL_ID);
    }

    @Test
    @DisplayName("É um alerta do núcleo, verificado ao registrar vacina ou medicamento e na rotina diária")
    void tipoEGatilhos() {
        assertEquals(TipoAlertaNucleo.PERIODO_CARENCIA, verificador.getTipo());
        assertEquals(
                Set.of(GatilhoAlerta.VACINACAO_REGISTRADA, GatilhoAlerta.MEDICAMENTO_REGISTRADO, GatilhoAlerta.ROTINA_DIARIA),
                verificador.getGatilhos());
    }

    @Nested
    @DisplayName("Requisito: avisar enquanto houver carência vigente")
    class Carencia {

        @Test
        @DisplayName("Em carência: abre alerta com a data de fim da carência")
        void emCarencia() {
            when(carenciaService.getDataFimCarencia(ANIMAL_ID)).thenReturn(Optional.of(LocalDate.of(2026, 12, 10)));

            OcorrenciaAlerta ocorrencia = verificador.avaliar(animal).orElseThrow();

            assertEquals("carencia-ate:2026-12-10", ocorrencia.referencia());
            assertEquals("Período de carência: o animal está em carência (vacinas ou medicamentos) até 10/12/2026.",
                    ocorrencia.mensagem());
        }

        @Test
        @DisplayName("Sem carência: não abre alerta")
        void semCarencia() {
            when(carenciaService.getDataFimCarencia(ANIMAL_ID)).thenReturn(Optional.empty());

            assertTrue(verificador.avaliar(animal).isEmpty());
        }
    }
}