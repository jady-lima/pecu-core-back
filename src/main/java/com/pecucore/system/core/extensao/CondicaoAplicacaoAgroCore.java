package com.pecucore.system.core.extensao;

import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;

import java.util.Locale;
import java.util.Map;

public class CondicaoAplicacaoAgroCore extends SpringBootCondition {

    static final String PROPRIEDADE = "agrocore.aplicacao";

    @Override
    public ConditionOutcome getMatchOutcome(ConditionContext context, AnnotatedTypeMetadata metadata) {
        Map<String, Object> atributos = metadata.getAnnotationAttributes(AplicacaoAgroCore.class.getName());
        String esperada = normalizar((String) atributos.get("value"));

        String ativa = lerAplicacaoAtiva(context.getEnvironment());

        if (esperada.equals(ativa)) {
            return ConditionOutcome.match("Aplicação " + esperada + " ativa em " + PROPRIEDADE);
        }

        return ConditionOutcome.noMatch(
                "Aplicação " + esperada + " inativa: " + PROPRIEDADE + "=" + ativa
        );
    }

    static String lerAplicacaoAtiva(Environment environment) {
        String valor = environment.getProperty(PROPRIEDADE);
        return valor != null ? normalizar(valor) : null;
    }

    private static String normalizar(String aplicacao) {
        return aplicacao.trim().toLowerCase(Locale.ROOT);
    }
}
