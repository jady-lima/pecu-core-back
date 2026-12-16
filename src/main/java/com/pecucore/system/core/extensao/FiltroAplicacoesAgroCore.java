package com.pecucore.system.core.extensao;

import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.core.type.filter.TypeFilter;

public class FiltroAplicacoesAgroCore implements TypeFilter {

    static final String PACOTE_NUCLEO = "com.pecucore.system.core";

    @Override
    public boolean match(MetadataReader leitor, MetadataReaderFactory fabrica) {
        String classe = leitor.getClassMetadata().getClassName();

        if (classe.startsWith(PACOTE_NUCLEO + ".")) {
            return false;
        }

        return !leitor.getAnnotationMetadata().hasAnnotation(AplicacaoAgroCore.class.getName());
    }
}
