package com.pecucore.system;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Pacotes do framework usados pelos testes de arquitetura.
 * O núcleo fica em core/; toda outra pasta em com/pecucore/system é uma aplicação (bovinos/, equinos/, ...).
 */
final class ModulosAgroCore {

    static final String BASE = "com.pecucore.system";
    static final String NUCLEO = "core";
    static final Path RAIZ = Path.of("src", "main", "java", "com", "pecucore", "system");

    private ModulosAgroCore() {
    }

    static List<String> pacotesDasAplicacoes() {
        try (Stream<Path> pastas = Files.list(RAIZ)) {
            return pastas
                    .filter(Files::isDirectory)
                    .map(pasta -> pasta.getFileName().toString())
                    .filter(pacote -> !pacote.equals(NUCLEO))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Núcleo + todas as aplicações, no formato usado pelo scanner do Spring. */
    static String[] pacotesParaVarredura() {
        return Stream.concat(Stream.of(NUCLEO), pacotesDasAplicacoes().stream())
                .map(pacote -> BASE + "." + pacote)
                .toArray(String[]::new);
    }
}
